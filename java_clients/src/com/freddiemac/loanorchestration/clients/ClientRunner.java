package com.freddiemac.loanorchestration.clients;

import com.freddiemac.loanorchestration.approval.SanctionListFaultException;
import com.freddiemac.loanorchestration.approval.types.LoanApplicationRequest;
import com.freddiemac.loanorchestration.approval.types.LoanApplicationResponse;
import com.freddiemac.loanorchestration.credit.types.CreditScoreRequest;
import com.freddiemac.loanorchestration.credit.types.CreditScoreResponse;
import com.freddiemac.loanorchestration.valuation.types.ValuationRequest;
import com.freddiemac.loanorchestration.valuation.types.ValuationResponse;
import com.freddiemac.loanorchestration.underwriting.types.UnderwritingRequest;
import com.freddiemac.loanorchestration.underwriting.types.UnderwritingResponse;
import com.freddiemac.loanorchestration.disbursement.types.DisbursementRequest;
import com.freddiemac.loanorchestration.disbursement.types.DisbursementResponse;
import com.freddiemac.loanorchestration.notification.types.NotificationRequest;
import com.freddiemac.loanorchestration.notification.types.NotificationResponse;

/**
 * Demo runner that demonstrates all Java clients calling SOA Suite via WSDL contracts.
 *
 * This runner shows the complete flow:
 * 1. LoanApprovalClient calls the main BPEL orchestration
 * 2. Individual service clients can call sub-composites directly
 *
 * WSDL Contracts Used:
 * - LoanApprovalProcess.wsdl (main orchestration entry)
 * - CreditProcess.wsdl
 * - ValuationProcess.wsdl
 * - UnderwritingProcess.wsdl
 * - DisbursementProcess.wsdl
 * - NotificationProcess.wsdl
 */
public class ClientRunner {

    public static void main(String[] args) {
        System.out.println("=========================================================================");
        System.out.println("  OSB SOA SUITE - JAVA CLIENT RUNNER");
        System.out.println("  Demonstrating Java → WSDL → SOA Suite call chain");
        System.out.println("=========================================================================");
        System.out.println();

        // Run main orchestration test
        runLoanApprovalTest();

        // Run individual service tests
        runCreditProcessTest();
        runValuationProcessTest();
        runUnderwritingProcessTest();
        runDisbursementProcessTest();
        runNotificationProcessTest();

        System.out.println("=========================================================================");
        System.out.println("  ALL CLIENT TESTS COMPLETED");
        System.out.println("=========================================================================");
    }

    private static void runLoanApprovalTest() {
        System.out.println("=== TEST: LoanApprovalClient → LoanApprovalProcess.wsdl ===");
        System.out.println("Operation: initiateLoan");
        System.out.println("Endpoint: http://localhost:8081/soap/LoanApprovalProcess");
        System.out.println();

        try {
            LoanApprovalClient client = new LoanApprovalClient();

            LoanApplicationRequest request = new LoanApplicationRequest(
                "Alice Johnson",
                "123-45-6789",
                300000.0,
                15000.0,
                "456 Elm St, Reston, VA",
                450000.0
            );

            LoanApplicationResponse response = client.initiateLoan(request);

            System.out.println("[SUCCESS] Loan ID: " + response.getLoanId());
            System.out.println("[SUCCESS] Status: " + response.getStatus());
            System.out.println("[SUCCESS] Decision: " + response.getDecision());

        } catch (SanctionListFaultException e) {
            System.out.println("[FAULT] Sanction List Match: " + e.getMessage());
        } catch (Exception e) {
            System.out.println("[ERROR] " + e.getMessage());
        }
        System.out.println();
    }

    private static void runCreditProcessTest() {
        System.out.println("=== TEST: CreditProcessClient → CreditProcess.wsdl ===");
        System.out.println("Operation: processCreditCheck");
        System.out.println("Endpoint: http://localhost:8082/soap/CreditProcess");
        System.out.println();

        try {
            CreditProcessClient client = new CreditProcessClient();
            CreditScoreResponse response = client.processCreditCheck(
                new CreditScoreRequest("555-66-7777")
            );
            System.out.println("[SUCCESS] Credit Score: " + response.getCreditScore());
        } catch (Exception e) {
            System.out.println("[ERROR] " + e.getMessage());
        }
        System.out.println();
    }

    private static void runValuationProcessTest() {
        System.out.println("=== TEST: ValuationProcessClient → ValuationProcess.wsdl ===");
        System.out.println("Operation: appraise");
        System.out.println("Endpoint: http://localhost:8083/soap/ValuationProcess");
        System.out.println();

        try {
            ValuationProcessClient client = new ValuationProcessClient();
            ValuationResponse response = client.appraise(
                new ValuationRequest("789 Oak Lane, McLean, VA", 500000.0)
            );
            System.out.println("[SUCCESS] Appraised Value: $" + response.getAppraisedValue());
        } catch (Exception e) {
            System.out.println("[ERROR] " + e.getMessage());
        }
        System.out.println();
    }

    private static void runUnderwritingProcessTest() {
        System.out.println("=== TEST: UnderwritingProcessClient → UnderwritingProcess.wsdl ===");
        System.out.println("Operation: processUnderwriting");
        System.out.println("Endpoint: http://localhost:8084/soap/UnderwritingProcess");
        System.out.println();

        try {
            UnderwritingProcessClient client = new UnderwritingProcessClient();
            UnderwritingResponse response = client.processUnderwriting(
                new UnderwritingRequest(750, 300000.0, 15000.0, 450000.0)
            );
            System.out.println("[SUCCESS] Decision: " + response.getDecision());
            System.out.println("[SUCCESS] Notes: " + response.getNotes());
        } catch (Exception e) {
            System.out.println("[ERROR] " + e.getMessage());
        }
        System.out.println();
    }

    private static void runDisbursementProcessTest() {
        System.out.println("=== TEST: DisbursementProcessClient → DisbursementProcess.wsdl ===");
        System.out.println("Operation: processDisbursement");
        System.out.println("Endpoint: http://localhost:8085/soap/DisbursementProcess");
        System.out.println();

        try {
            DisbursementProcessClient client = new DisbursementProcessClient();
            DisbursementResponse response = client.processDisbursement(
                new DisbursementRequest(1002L, 300000.0)
            );
            System.out.println("[SUCCESS] " + response.getMessage());
        } catch (Exception e) {
            System.out.println("[ERROR] " + e.getMessage());
        }
        System.out.println();
    }

    private static void runNotificationProcessTest() {
        System.out.println("=== TEST: NotificationProcessClient → NotificationProcess.wsdl ===");
        System.out.println("Operation: processNotification");
        System.out.println("Endpoint: http://localhost:8086/soap/NotificationProcess");
        System.out.println();

        try {
            NotificationProcessClient client = new NotificationProcessClient();
            NotificationResponse response = client.processNotification(
                new NotificationRequest(1002L, "Alice Johnson", "APPROVED")
            );
            System.out.println("[SUCCESS] " + response.getMessage());
        } catch (Exception e) {
            System.out.println("[ERROR] " + e.getMessage());
        }
        System.out.println();
    }
}
