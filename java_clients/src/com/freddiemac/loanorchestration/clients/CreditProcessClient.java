package com.freddiemac.loanorchestration.clients;

import javax.xml.namespace.QName;
import javax.xml.ws.Service;
import java.net.URL;

import com.freddiemac.loanorchestration.credit.CreditProcessPort;
import com.freddiemac.loanorchestration.credit.types.CreditScoreRequest;
import com.freddiemac.loanorchestration.credit.types.CreditScoreResponse;

/**
 * JAX-WS client that calls CreditProcess SOA composite via WSDL.
 * Direct call to credit check service (bypasses main orchestration).
 *
 * WSDL Contract: soa-credit-composite/CreditProcess.wsdl
 * Service: creditprocess_client_ep
 * PortType: CreditProcess
 * Operation: processCreditCheck
 * Endpoint: http://localhost:8082/soap/CreditProcess
 */
public class CreditProcessClient {

    private static final String WSDL_URL = "http://localhost:8082/soap/CreditProcess?wsdl";
    private static final String NAMESPACE = "http://xmlns.oracle.com/LoanOrchestration/CreditProcess";
    private static final String SERVICE_NAME = "creditprocess_client_ep";

    private final CreditProcessPort port;

    public CreditProcessClient() throws Exception {
        URL wsdlURL = new URL(WSDL_URL);
        QName serviceName = new QName(NAMESPACE, SERVICE_NAME);
        Service service = Service.create(wsdlURL, serviceName);
        this.port = service.getPort(CreditProcessPort.class);
    }

    public CreditProcessClient(String wsdlUrl) throws Exception {
        URL wsdlURL = new URL(wsdlUrl);
        QName serviceName = new QName(NAMESPACE, SERVICE_NAME);
        Service service = Service.create(wsdlURL, serviceName);
        this.port = service.getPort(CreditProcessPort.class);
    }

    /**
     * Calls the SOA Suite CreditProcess.processCreditCheck operation.
     * Returns credit score for the given SSN.
     */
    public CreditScoreResponse processCreditCheck(CreditScoreRequest request) {
        System.out.println("[CreditProcessClient] Calling SOA Suite: processCreditCheck");
        System.out.println("[CreditProcessClient] WSDL: " + WSDL_URL);
        System.out.println("[CreditProcessClient] SSN: " + request.getSsn());

        CreditScoreResponse response = port.processCreditCheck(request);

        System.out.println("[CreditProcessClient] Response received - Score: " + response.getCreditScore());
        return response;
    }

    public static void main(String[] args) {
        System.out.println("=========================================================================");
        System.out.println("     CREDIT PROCESS CLIENT - Calling SOA Suite via WSDL");
        System.out.println("=========================================================================");

        try {
            CreditProcessClient client = new CreditProcessClient();

            // Test standard SSN
            System.out.println("\n--- TEST: Standard SSN (Expected: 720) ---");
            CreditScoreResponse response = client.processCreditCheck(
                new CreditScoreRequest("123-45-6789")
            );
            System.out.println("[RESULT] Credit Score: " + response.getCreditScore());

        } catch (Exception e) {
            System.err.println("[CreditProcessClient] Error: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
