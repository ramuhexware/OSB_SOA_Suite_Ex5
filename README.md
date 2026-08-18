# OSB_SOA_Suite_Ex5

## Call Chain and Interaction Flow

Here is the complete call chain and interaction flow between the **Java Client**, **WSDL Contracts**, **`composite.xml`**, **BPEL Orchestrator**, and the downstream **Java Services** in this application.

---

### 1. Interaction Call Chain Diagram

```mermaid
sequenceDiagram
    autonumber
    actor Client as Java Client<br/>(ClientRunner)
    participant WSDL_EP as WSDL Entry Point<br/>(LoanApprovalProcess.wsdl)
    participant Composite as SOA Composite<br/>(composite.xml)
    participant BPEL as BPEL Process<br/>(LoanApprovalProcess.bpel)
    participant CreditService as Java Credit Service<br/>(CreditProcessImpl)
    participant ValuationService as Java Valuation Service<br/>(ValuationProcessImpl)
    participant UnderwritingService as Java Underwriting Service<br/>(UnderwritingProcessImpl)
    participant DisbursementService as Java Disbursement Service<br/>(DisbursementProcessImpl)
    participant NotificationService as Java Notification Service<br/>(NotificationProcessImpl)

    Note over Client,WSDL_EP: Step 1: Client Invocation
    Client->>WSDL_EP: Call initiateLoan(LoanApplicationRequest)
    WSDL_EP->>Composite: SOAP Request routed to Service Port (loanapproval_client_ep)
    
    Note over Composite,BPEL: Step 2: Service Wire Routing
    Composite->>BPEL: Route payload via Wire: loanapproval_client_ep -> LoanApprovalProcess

    Note over BPEL: Step 3: BPEL Processing & Orchestration
    BPEL->>BPEL: Validate Sanction Watchlist (Immediate Exit check)
    
    Note over BPEL,CreditService: Step 4: Credit Check Invoke
    BPEL->>Composite: Call CreditProcessRef
    Composite->>CreditService: SOAP POST CreditCheckRequest to port 8082
    CreditService-->>Composite: CreditScoreResponse
    Composite-->>BPEL: Return creditScore

    Note over BPEL,ValuationService: Step 5: Appraisal Valuation Invoke
    BPEL->>Composite: Call ValuationProcessRef
    Composite->>ValuationService: SOAP POST ValuationRequest to port 8083
    ValuationService-->>Composite: ValuationResponse (appraisedValue)
    Composite-->>BPEL: Return appraisedValue

    Note over BPEL: Watchlist check (FraudAlertFault throws compensation if SSN ends in '9999')

    Note over BPEL,UnderwritingService: Step 6: Underwriting Evaluation Invoke
    BPEL->>Composite: Call UnderwritingProcessRef (creditScore, appraisedValue, etc.)
    Composite->>UnderwritingService: SOAP POST UnderwritingRequest to port 8084
    UnderwritingService-->>Composite: UnderwritingResponse (decision: AUTO_APPROVED)
    Composite-->>BPEL: Return decision & notes

    alt decision == 'AUTO_APPROVED'
        Note over BPEL,DisbursementService: Step 7a: Disbursement Invoke
        BPEL->>Composite: Call DisbursementProcessRef
        Composite->>DisbursementService: SOAP POST DisbursementRequest to port 8085
        DisbursementService-->>Composite: DisbursementResponse
        Composite-->>BPEL: Return success message

        Note over BPEL,NotificationService: Step 7b: Notification Invoke
        BPEL->>Composite: Call NotificationProcessRef
        Composite->>NotificationService: SOAP POST NotificationRequest to port 8086
        NotificationService-->>Composite: NotificationResponse
        Composite-->>BPEL: Return success message
    end

    Note over BPEL,Client: Step 8: Final Response Delivery
    BPEL-->>Composite: Return LoanApplicationResponse
    Composite-->>WSDL_EP: SOAP response returned
    WSDL_EP-->>Client: Final client reply (loanId, status, decision)
```

---

### 2. Breakdown of File Interactions

| File Path | Role in the Call Chain |
| :--- | :--- |
| **[ClientRunner.java](file:///c:/ramu/Project_Assignment/RapidX/FreddeMac_Project_RapidX/Work/OSB_SOA_Suite_Research_Notes/OSB_SOA_Suite_Ex5/java_clients/src/com/freddiemac/loanorchestration/clients/ClientRunner.java)** | **Trigger Point:** Represents the external client system. It instantiates the [LoanApprovalClient](file:///c:/ramu/Project_Assignment/RapidX/FreddeMac_Project_RapidX/Work/OSB_SOA_Suite_Research_Notes/OSB_SOA_Suite_Ex5/java_clients/src/com/freddiemac/loanorchestration/clients/LoanApprovalClient.java) class and invokes the service. |
| **[LoanApprovalProcess.wsdl](file:///c:/ramu/Project_Assignment/RapidX/FreddeMac_Project_RapidX/Work/OSB_SOA_Suite_Research_Notes/OSB_SOA_Suite_Ex5/loan-service-soa/LoanApprovalProcess.wsdl)** | **Contract & Port:** Standardizes the messages (`LoanApprovalRequestMessage` & `LoanApprovalResponseMessage`) and specifies the network endpoint `http://localhost:8081/soap/LoanApprovalProcess`. |
| **[composite.xml](file:///c:/ramu/Project_Assignment/RapidX/FreddeMac_Project_RapidX/Work/OSB_SOA_Suite_Research_Notes/OSB_SOA_Suite_Ex5/loan-service-soa/composite.xml)** | **Wiring & Routing Assembly:** <br>• Exposes the entry service endpoint (`loanapproval_client_ep`).<br>• Declares the internal BPEL orchestration component.<br>• Defined wires matching incoming services to the BPEL engine and mapping BPEL outgoing references to actual physical URL service endpoints (like `http://localhost:8082/soap/CreditProcess`). |
| **[LoanApprovalProcess.bpel](file:///c:/ramu/Project_Assignment/RapidX/FreddeMac_Project_RapidX/Work/OSB_SOA_Suite_Research_Notes/OSB_SOA_Suite_Ex5/loan-service-soa/LoanApprovalProcess.bpel)** | **Orchestration Logic Engine:** Contains the sequence of operations. It receives the request, processes the rules, coordinates calls to references, manages transactions/compensation, and returns the response. |
| **Downstream Java Mock Services** | **Execution Endpoint Services:** Expose SOAP endpoints (e.g. via `javax.jws.WebService` annotations) that act as the systems of record: <br>• [CreditProcessImpl.java](file:///c:/ramu/Project_Assignment/RapidX/FreddeMac_Project_RapidX/Work/OSB_SOA_Suite_Research_Notes/OSB_SOA_Suite_Ex5/java_projects/credit_service/src/com/freddiemac/loanorchestration/credit/CreditProcessImpl.java) on port `8082`<br>• [ValuationProcessImpl.java](file:///c:/ramu/Project_Assignment/RapidX/FreddeMac_Project_RapidX/Work/OSB_SOA_Suite_Research_Notes/OSB_SOA_Suite_Ex5/java_projects/valuation_service/src/com/freddiemac/loanorchestration/valuation/ValuationProcessImpl.java) on port `8083`<br>• [UnderwritingProcessImpl.java](file:///c:/ramu/Project_Assignment/RapidX/FreddeMac_Project_RapidX/Work/OSB_SOA_Suite_Research_Notes/OSB_SOA_Suite_Ex5/java_projects/underwriting_service/src/com/freddiemac/loanorchestration/underwriting/UnderwritingProcessImpl.java) on port `8084`<br>• [DisbursementProcessImpl.java](file:///c:/ramu/Project_Assignment/RapidX/FreddeMac_Project_RapidX/Work/OSB_SOA_Suite_Research_Notes/OSB_SOA_Suite_Ex5/java_projects/disbursement_service/src/com/freddiemac/loanorchestration/disbursement/DisbursementProcessImpl.java) on port `8085`<br>• [NotificationProcessImpl.java](file:///c:/ramu/Project_Assignment/RapidX/FreddeMac_Project_RapidX/Work/OSB_SOA_Suite_Research_Notes/OSB_SOA_Suite_Ex5/java_projects/notification_service/src/com/freddiemac/loanorchestration/notification/NotificationProcessImpl.java) on port `8086` |
