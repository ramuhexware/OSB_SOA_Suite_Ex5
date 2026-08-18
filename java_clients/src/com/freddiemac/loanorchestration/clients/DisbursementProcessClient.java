package com.freddiemac.loanorchestration.clients;

import javax.xml.namespace.QName;
import javax.xml.ws.Service;
import java.net.URL;

import com.freddiemac.loanorchestration.disbursement.DisbursementProcessPort;
import com.freddiemac.loanorchestration.disbursement.types.DisbursementRequest;
import com.freddiemac.loanorchestration.disbursement.types.DisbursementResponse;

/**
 * JAX-WS client that calls DisbursementProcess SOA composite via WSDL.
 * Provides loan funds disbursement services.
 *
 * WSDL Contract: soa-disbursement-composite/DisbursementProcess.wsdl
 * Service: disbursementprocess_client_ep
 * PortType: DisbursementProcess
 * Operation: processDisbursement
 * Endpoint: http://localhost:8085/soap/DisbursementProcess
 */
public class DisbursementProcessClient {

    private static final String WSDL_URL = "http://localhost:8085/soap/DisbursementProcess?wsdl";
    private static final String NAMESPACE = "http://xmlns.oracle.com/LoanOrchestration/DisbursementProcess";
    private static final String SERVICE_NAME = "disbursementprocess_client_ep";

    private final DisbursementProcessPort port;

    public DisbursementProcessClient() throws Exception {
        URL wsdlURL = new URL(WSDL_URL);
        QName serviceName = new QName(NAMESPACE, SERVICE_NAME);
        Service service = Service.create(wsdlURL, serviceName);
        this.port = service.getPort(DisbursementProcessPort.class);
    }

    public DisbursementProcessClient(String wsdlUrl) throws Exception {
        URL wsdlURL = new URL(wsdlUrl);
        QName serviceName = new QName(NAMESPACE, SERVICE_NAME);
        Service service = Service.create(wsdlURL, serviceName);
        this.port = service.getPort(DisbursementProcessPort.class);
    }

    /**
     * Calls the SOA Suite DisbursementProcess.processDisbursement operation.
     * Disburses loan funds to the borrower's account.
     */
    public DisbursementResponse processDisbursement(DisbursementRequest request) {
        System.out.println("[DisbursementProcessClient] Calling SOA Suite: processDisbursement");
        System.out.println("[DisbursementProcessClient] WSDL: " + WSDL_URL);
        System.out.println("[DisbursementProcessClient] Loan ID: " + request.getLoanId());
        System.out.println("[DisbursementProcessClient] Amount: $" + request.getLoanAmount());

        DisbursementResponse response = port.processDisbursement(request);

        System.out.println("[DisbursementProcessClient] Disbursement completed: " + response.getMessage());
        return response;
    }

    public static void main(String[] args) {
        System.out.println("=========================================================================");
        System.out.println("     DISBURSEMENT PROCESS CLIENT - Calling SOA Suite via WSDL");
        System.out.println("=========================================================================");

        try {
            DisbursementProcessClient client = new DisbursementProcessClient();

            System.out.println("\n--- TEST: Loan Disbursement ---");
            DisbursementResponse response = client.processDisbursement(
                new DisbursementRequest(1001L, 250000.0)
            );
            System.out.println("[RESULT] " + response.getMessage());

        } catch (Exception e) {
            System.err.println("[DisbursementProcessClient] Error: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
