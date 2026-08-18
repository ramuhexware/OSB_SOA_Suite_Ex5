package com.freddiemac.loanorchestration.clients;

import javax.xml.namespace.QName;
import javax.xml.ws.Service;
import java.net.URL;

import com.freddiemac.loanorchestration.underwriting.UnderwritingProcessPort;
import com.freddiemac.loanorchestration.underwriting.types.UnderwritingRequest;
import com.freddiemac.loanorchestration.underwriting.types.UnderwritingResponse;

/**
 * JAX-WS client that calls UnderwritingProcess SOA composite via WSDL.
 * Provides loan underwriting decision services.
 *
 * WSDL Contract: soa-underwriting-composite/UnderwritingProcess.wsdl
 * Service: underwritingprocess_client_ep
 * PortType: UnderwritingProcess
 * Operation: processUnderwriting
 * Endpoint: http://localhost:8084/soap/UnderwritingProcess
 */
public class UnderwritingProcessClient {

    private static final String WSDL_URL = "http://localhost:8084/soap/UnderwritingProcess?wsdl";
    private static final String NAMESPACE = "http://xmlns.oracle.com/LoanOrchestration/UnderwritingProcess";
    private static final String SERVICE_NAME = "underwritingprocess_client_ep";

    private final UnderwritingProcessPort port;

    public UnderwritingProcessClient() throws Exception {
        URL wsdlURL = new URL(WSDL_URL);
        QName serviceName = new QName(NAMESPACE, SERVICE_NAME);
        Service service = Service.create(wsdlURL, serviceName);
        this.port = service.getPort(UnderwritingProcessPort.class);
    }

    public UnderwritingProcessClient(String wsdlUrl) throws Exception {
        URL wsdlURL = new URL(wsdlUrl);
        QName serviceName = new QName(NAMESPACE, SERVICE_NAME);
        Service service = Service.create(wsdlURL, serviceName);
        this.port = service.getPort(UnderwritingProcessPort.class);
    }

    /**
     * Calls the SOA Suite UnderwritingProcess.processUnderwriting operation.
     * Returns loan decision (AUTO_APPROVED, AUTO_REJECTED, or MANUAL_REVIEW).
     */
    public UnderwritingResponse processUnderwriting(UnderwritingRequest request) {
        System.out.println("[UnderwritingProcessClient] Calling SOA Suite: processUnderwriting");
        System.out.println("[UnderwritingProcessClient] WSDL: " + WSDL_URL);
        System.out.println("[UnderwritingProcessClient] Credit Score: " + request.getCreditScore());
        System.out.println("[UnderwritingProcessClient] Loan Amount: $" + request.getLoanAmount());

        UnderwritingResponse response = port.processUnderwriting(request);

        System.out.println("[UnderwritingProcessClient] Decision: " + response.getDecision());
        return response;
    }

    public static void main(String[] args) {
        System.out.println("=========================================================================");
        System.out.println("     UNDERWRITING PROCESS CLIENT - Calling SOA Suite via WSDL");
        System.out.println("=========================================================================");

        try {
            UnderwritingProcessClient client = new UnderwritingProcessClient();

            // Test good credit score
            System.out.println("\n--- TEST: Good Credit (Expected: AUTO_APPROVED) ---");
            UnderwritingResponse response = client.processUnderwriting(
                new UnderwritingRequest(720, 250000.0, 12000.0, 400000.0)
            );
            System.out.println("[RESULT] Decision: " + response.getDecision());
            System.out.println("[RESULT] Notes: " + response.getNotes());

        } catch (Exception e) {
            System.err.println("[UnderwritingProcessClient] Error: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
