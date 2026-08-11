package com.freddiemac.loanorchestration.approval;

import javax.jws.WebService;
import java.util.Date;

import com.freddiemac.loanorchestration.approval.types.*;
import com.freddiemac.loanorchestration.credit.*;
import com.freddiemac.loanorchestration.valuation.*;
import com.freddiemac.loanorchestration.underwriting.*;
import com.freddiemac.loanorchestration.disbursement.*;
import com.freddiemac.loanorchestration.notification.*;

@WebService(
    serviceName = "LoanApprovalService",
    portName = "LoanApprovalProcessPort",
    targetNamespace = "http://xmlns.oracle.com/LoanOrchestration/LoanApprovalProcess",
    endpointInterface = "com.freddiemac.loanorchestration.approval.LoanApprovalProcessPort"
)
public class LoanApprovalProcessImpl implements LoanApprovalProcessPort {

    private final CreditProcessPort creditService;
    private final ValuationProcessPort valuationService;
    private final UnderwritingProcessPort underwritingService;
    private final DisbursementProcessPort disbursementService;
    private final NotificationProcessPort notificationService;

    /**
     * Dependency injection constructor.
     */
    public LoanApprovalProcessImpl(CreditProcessPort creditService,
                                   ValuationProcessPort valuationService,
                                   UnderwritingProcessPort underwritingService,
                                   DisbursementProcessPort disbursementService,
                                   NotificationProcessPort notificationService) {
        this.creditService = creditService;
        this.valuationService = valuationService;
        this.underwritingService = underwritingService;
        this.disbursementService = disbursementService;
        this.notificationService = notificationService;
    }

    /**
     * Default constructor with mock services for testing.
     */
    public LoanApprovalProcessImpl() {
        this.creditService = new CreditProcessImpl();
        this.valuationService = new ValuationProcessImpl();
        this.underwritingService = new UnderwritingProcessImpl();
        this.disbursementService = new DisbursementProcessImpl();
        this.notificationService = new NotificationProcessImpl();
    }

    @Override
    public LoanApplicationResponse initiateLoan(LoanApplicationRequest payload) 
            throws SanctionListFaultException {
        
        System.out.println("\n[BPEL-ORCHESTRATION] >>> Ingesting Loan Approval Request for: " + payload.getApplicantName());
        System.out.println("[BPEL-ORCHESTRATION] SSN: " + payload.getSsn() + " | Amount requested: $" + payload.getLoanAmount());

        // 1. Sanction Watchlist Exit (Immediate check)
        String applicantName = payload.getApplicantName();
        String ssn = payload.getSsn();
        if (applicantName.toLowerCase().contains("voldemort") || "000-00-6666".equals(ssn)) {
            System.out.println("[BPEL-ORCHESTRATION] [CheckSanctionList] SECURITY WATCHLIST HIT: Blocking process.");
            FaultDetail fault = new FaultDetail(
                "OFAC-403",
                "Security Exit: Applicant matches Office of Foreign Assets Control sanction list.",
                new Date()
            );
            throw new SanctionListFaultException("OFAC Sanction list match blocked orchestration.", fault);
        }

        // 2. Invoke Standalone Credit Sub-composite (with CreditServiceDownFault handler)
        System.out.println("[BPEL-ORCHESTRATION] Invoking Credit Bureau Check Sub-process...");
        com.freddiemac.loanorchestration.credit.types.CreditScoreResponse creditResponse = null;
        try {
            creditResponse = creditService.processCreditCheck(
                new com.freddiemac.loanorchestration.credit.types.CreditScoreRequest(ssn)
            );
        } catch (Exception e) {
            if (e.getMessage() != null && e.getMessage().contains("CreditServiceDownFault")) {
                System.out.println("[BPEL-ORCHESTRATION] [CreditServiceDownFault Catch] System fault handled: credit service offline.");
                return new LoanApplicationResponse(
                    0L,
                    "REJECTED",
                    "REJECTED",
                    "System fault: Credit check service is offline. Please try again later."
                );
            }
            throw e;
        }
        int creditScore = creditResponse.getCreditScore();
        System.out.println("[BPEL-ORCHESTRATION] Credit check completed. Score: " + creditScore);

        // 3. Invoke Standalone Valuation Sub-composite (within ValuationScope)
        System.out.println("[BPEL-ORCHESTRATION] Invoking Property Valuation Sub-process...");
        com.freddiemac.loanorchestration.valuation.types.ValuationResponse valuationResponse = null;
        boolean valuationExecuted = false;
        try {
            valuationResponse = valuationService.appraise(
                new com.freddiemac.loanorchestration.valuation.types.ValuationRequest(
                    payload.getPropertyAddress(),
                    payload.getPropertyValue()
                )
            );
            valuationExecuted = true;
            System.out.println("[BPEL-ORCHESTRATION] Property valuation completed. Appraised Value: $" + valuationResponse.getAppraisedValue());
        } catch (Exception e) {
            System.out.println("[BPEL-ERROR] System fault in ValuationScope: " + e.getMessage());
            throw e;
        }

        // 4. Fraud Watchlist Check (Simulating Watchlist fault throwing and compensation)
        String cleanSsn = ssn.replace("-", "").trim();
        if (cleanSsn.endsWith("9999")) {
            System.out.println("[BPEL-ORCHESTRATION] [FraudAlertFault] WATCHLIST SUSPICIOUS SSN DETECTED. Cancelling process.");
            
            // Compensate target="ValuationScope"
            if (valuationExecuted) {
                System.out.println("[BPEL-SAGA-COMPENSATION] Triggering compensation on ValuationScope (appraisal refund)...");
                valuationService.refund(
                    new com.freddiemac.loanorchestration.valuation.types.RefundRequest(payload.getPropertyAddress())
                );
            }
            
            return new LoanApplicationResponse(
                0L,
                "REJECTED",
                "REJECTED",
                "Saga compensated: Fraud watchlist match triggered valuation fee refund."
            );
        }

        // 5. Invoke Underwriting composite
        System.out.println("[BPEL-ORCHESTRATION] Invoking Rules Engine Underwriting Sub-process...");
        com.freddiemac.loanorchestration.underwriting.types.UnderwritingResponse underwritingResponse = underwritingService.processUnderwriting(
            new com.freddiemac.loanorchestration.underwriting.types.UnderwritingRequest(
                creditScore,
                payload.getLoanAmount(),
                payload.getMonthlyIncome(),
                valuationResponse.getAppraisedValue()
            )
        );

        // 6. Decision Routing & final step invocations
        String decision = underwritingResponse.getDecision();
        String notes = underwritingResponse.getNotes();
        System.out.println("[BPEL-ORCHESTRATION] Routing Decision based on underwriting results: " + decision);

        if ("AUTO_APPROVED".equals(decision)) {
            // Call standalone Disbursement composite
            System.out.println("[BPEL-ORCHESTRATION] Invoking Funds Disbursement Sub-process...");
            disbursementService.processDisbursement(
                new com.freddiemac.loanorchestration.disbursement.types.DisbursementRequest(
                    1003L,
                    payload.getLoanAmount()
                )
            );

            // Call Notification composite
            System.out.println("[BPEL-ORCHESTRATION] Invoking Email Notification Sub-process (Approved Notice)...");
            notificationService.processNotification(
                new com.freddiemac.loanorchestration.notification.types.NotificationRequest(
                    1003L,
                    applicantName,
                    "APPROVED"
                )
            );

            return new LoanApplicationResponse(
                1003L,
                "DISBURSED",
                "APPROVED",
                notes
            );
        } 
        else if ("AUTO_REJECTED".equals(decision)) {
            // Call Notification composite (rejection notification)
            System.out.println("[BPEL-ORCHESTRATION] Invoking Email Notification Sub-process (Rejection Notice)...");
            notificationService.processNotification(
                new com.freddiemac.loanorchestration.notification.types.NotificationRequest(
                    1003L,
                    applicantName,
                    "REJECTED"
                )
            );

            return new LoanApplicationResponse(
                1003L,
                "REJECTED",
                "REJECTED",
                notes
            );
        } 
        else {
            // Manual Review routing
            System.out.println("[BPEL-ORCHESTRATION] Routing loan to manual queue. No immediate dispatch/disbursal.");
            return new LoanApplicationResponse(
                1003L,
                "PENDING_MANUAL_REVIEW",
                "PENDING",
                notes
            );
        }
    }
}
