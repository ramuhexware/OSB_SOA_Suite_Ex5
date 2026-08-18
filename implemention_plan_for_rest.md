# Implementation Plan: SOAP to REST Migration

This implementation plan details the transition of the loan orchestration application from a SOAP/XML-based interface to a REST/JSON-based interface. This includes modifications to the main SOA composite, BPEL orchestrator, Java mock services, and Java client test runner.

## User Review Required

> [!IMPORTANT]
> **Data Type Transformation**: In Oracle SOA Suite, BPEL works internally with XML. The transition to REST requires using the REST Adapter (`binding.rest`) in [composite.xml](file:///c:/ramu/Project_Assignment/RapidX/FreddeMac_Project_RapidX/Work/OSB_SOA_Suite_Research_Notes/OSB_SOA_Suite_Ex5/loan-service-soa/composite.xml) which handles the translation between JSON (input/output from client) and XML (internally used by BPEL).
> 
> **WADL Contracts**: REST bindings in Oracle SOA Suite are defined using Web Application Description Language (WADL) rather than WSDL files. New `.wadl` files must be created for the main service and each of the outbound references.

---

## Open Questions

> [!NOTE]
> **Hosting Java REST Services**: The current mock Java services are standalone Java classes called via JVM injection in the test runners, and they are compiled using `javac`. To mock REST API endpoints, do you prefer using Java's built-in `com.sun.net.httpserver.HttpServer` with JAX-RS (Jersey) or introducing a lightweight framework (e.g., SparkJava or Javalin)? We propose using the built-in JDK `HttpServer` to keep dependencies minimal.

---

## Proposed Changes

### 1. SOA Composite Component (XML/BPEL)

We will modify the core metadata, WADL contracts, and partner links to use REST bindings instead of SOAP bindings.

#### [MODIFY] [composite.xml](file:///c:/ramu/Project_Assignment/RapidX/FreddeMac_Project_RapidX/Work/OSB_SOA_Suite_Research_Notes/OSB_SOA_Suite_Ex5/loan-service-soa/composite.xml)
- Replace `<service name="loanapproval_client_ep">` `<binding.ws>` with `<binding.rest config="LoanApprovalProcess.wadl"/>`.
- Replace downstream reference bindings `<binding.ws>` with `<binding.rest>` configurations pointing to the REST URL endpoints:
  - Credit Process: `http://localhost:8082/api/credit-check`
  - Valuation Process: `http://localhost:8083/api/appraisals`
  - Underwriting Process: `http://localhost:8084/api/underwrite`
  - Disbursement Process: `http://localhost:8085/api/disbursements`
  - Notification Process: `http://localhost:8086/api/notifications`

#### [NEW] [LoanApprovalProcess.wadl](file:///c:/ramu/Project_Assignment/RapidX/FreddeMac_Project_RapidX/Work/OSB_SOA_Suite_Research_Notes/OSB_SOA_Suite_Ex5/loan-service-soa/LoanApprovalProcess.wadl)
- Define the REST resources, HTTP methods (`POST`), input parameters, and link them to the JSON-to-XML schema mappings.

#### [NEW] Outbound WADL Contracts
- [CreditProcess.wadl](file:///c:/ramu/Project_Assignment/RapidX/FreddeMac_Project_RapidX/Work/OSB_SOA_Suite_Research_Notes/OSB_SOA_Suite_Ex5/soa-credit-composite/CreditProcess.wadl)
- [ValuationProcess.wadl](file:///c:/ramu/Project_Assignment/RapidX/FreddeMac_Project_RapidX/Work/OSB_SOA_Suite_Research_Notes/OSB_SOA_Suite_Ex5/soa-valuation-composite/ValuationProcess.wadl)
- [UnderwritingProcess.wadl](file:///c:/ramu/Project_Assignment/RapidX/FreddeMac_Project_RapidX/Work/OSB_SOA_Suite_Research_Notes/OSB_SOA_Suite_Ex5/soa-underwriting-composite/UnderwritingProcess.wadl)
- [DisbursementProcess.wadl](file:///c:/ramu/Project_Assignment/RapidX/FreddeMac_Project_RapidX/Work/OSB_SOA_Suite_Research_Notes/OSB_SOA_Suite_Ex5/soa-disbursement-composite/DisbursementProcess.wadl)
- [NotificationProcess.wadl](file:///c:/ramu/Project_Assignment/RapidX/FreddeMac_Project_RapidX/Work/OSB_SOA_Suite_Research_Notes/OSB_SOA_Suite_Ex5/soa-notification-composite/NotificationProcess.wadl)

#### [MODIFY] [LoanApprovalProcess.bpel](file:///c:/ramu/Project_Assignment/RapidX/FreddeMac_Project_RapidX/Work/OSB_SOA_Suite_Research_Notes/OSB_SOA_Suite_Ex5/loan-service-soa/LoanApprovalProcess.bpel)
- Update `<import>` definitions to import WADL specifications.
- Adjust partner link definitions to reference the newly defined WADL portTypes and operations.

---

### 2. Java Mock Services (`java_projects`)

Update the mock services to expose REST endpoints instead of SOAP/JAX-WS interfaces.

#### [MODIFY] Downstream Service Implementation Files
Annotate endpoints with JAX-RS annotations or map requests/responses using JSON:
- [CreditProcessImpl.java](file:///c:/ramu/Project_Assignment/RapidX/FreddeMac_Project_RapidX/Work/OSB_SOA_Suite_Research_Notes/OSB_SOA_Suite_Ex5/java_projects/credit_service/src/com/freddiemac/loanorchestration/credit/CreditProcessImpl.java)
- [ValuationProcessImpl.java](file:///c:/ramu/Project_Assignment/RapidX/FreddeMac_Project_RapidX/Work/OSB_SOA_Suite_Research_Notes/OSB_SOA_Suite_Ex5/java_projects/valuation_service/src/com/freddiemac/loanorchestration/valuation/ValuationProcessImpl.java)
- [UnderwritingProcessImpl.java](file:///c:/ramu/Project_Assignment/RapidX/FreddeMac_Project_RapidX/Work/OSB_SOA_Suite_Research_Notes/OSB_SOA_Suite_Ex5/java_projects/underwriting_service/src/com/freddiemac/loanorchestration/underwriting/UnderwritingProcessImpl.java)
- [DisbursementProcessImpl.java](file:///c:/ramu/Project_Assignment/RapidX/FreddeMac_Project_RapidX/Work/OSB_SOA_Suite_Research_Notes/OSB_SOA_Suite_Ex5/java_projects/disbursement_service/src/com/freddiemac/loanorchestration/disbursement/DisbursementProcessImpl.java)
- [NotificationProcessImpl.java](file:///c:/ramu/Project_Assignment/RapidX/FreddeMac_Project_RapidX/Work/OSB_SOA_Suite_Research_Notes/OSB_SOA_Suite_Ex5/java_projects/notification_service/src/com/freddiemac/loanorchestration/notification/NotificationProcessImpl.java)

#### [NEW] [RestServiceRunner.java](file:///c:/ramu/Project_Assignment/RapidX/FreddeMac_Project_RapidX/Work/OSB_SOA_Suite_Research_Notes/OSB_SOA_Suite_Ex5/java_projects/shared_stubs/src/com/freddiemac/loanorchestration/rest/RestServiceRunner.java)
- Startup program that initiates independent HTTP Servers to host the mock JSON service endpoints on ports `8082`, `8083`, `8084`, `8085`, and `8086`.

---

### 3. Java Client (`java_clients`)

Transition the test clients to communicate over REST/JSON.

#### [MODIFY] [ClientRunner.java](file:///c:/ramu/Project_Assignment/RapidX/FreddeMac_Project_RapidX/Work/OSB_SOA_Suite_Research_Notes/OSB_SOA_Suite_Ex5/java_clients/src/com/freddiemac/loanorchestration/clients/ClientRunner.java)
- Refactor all test suites (`runLoanApprovalTest`, `runCreditProcessTest`, etc.) to use `java.net.http.HttpClient` sending HTTP requests with `Content-Type: application/json` headers instead of using the SOAP Client stubs.

---

## Verification Plan

### Automated/Manual Verification
1. **Compilation Check**: Run the build script to ensure all REST Java files compile cleanly:
   ```powershell
   cd c:\ramu\Project_Assignment\RapidX\FreddeMac_Project_RapidX\Work\OSB_SOA_Suite_Research_Notes\OSB_SOA_Suite_Ex5\java_projects
   .\build_and_run.ps1
   ```
2. **REST Endpoint Testing**: Initiate mock services and test using `curl` or PowerShell `Invoke-RestMethod`:
   ```powershell
   # Call credit check service
   Invoke-RestMethod -Uri "http://localhost:8082/api/credit-check" -Method Post -Body '{"ssn":"123-45-6789"}' -ContentType "application/json"
   ```
3. **End-to-End Orchestration Validation**: Run the Java client suite (`ClientRunner`) to verify all scenarios:
   - **Auto-Approval Scenario**: Returns standard approval decision notes.
   - **Watchlist hit**: Blocks Voldemort with an HTTP status code representing error conditions.
   - **Saga Compensation (Refund)**: Invokes the Valuation REST Refund API endpoint.
   - **Credit Bureau Down Fault**: Triggers standard HTTP 503 error handling.
