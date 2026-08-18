package com.freddiemac.loanorchestration.clients;

import javax.xml.namespace.QName;
import javax.xml.ws.Service;
import java.net.URL;

import com.freddiemac.loanorchestration.valuation.ValuationProcessPort;
import com.freddiemac.loanorchestration.valuation.types.ValuationRequest;
import com.freddiemac.loanorchestration.valuation.types.ValuationResponse;
import com.freddiemac.loanorchestration.valuation.types.RefundRequest;
import com.freddiemac.loanorchestration.valuation.types.RefundResponse;

/**
 * JAX-WS client that calls ValuationProcess SOA composite via WSDL.
 * Provides property appraisal and refund services.
 *
 * WSDL Contract: soa-valuation-composite/ValuationProcess.wsdl
 * Service: valuationprocess_client_ep
 * PortType: ValuationProcess
 * Operations: appraise, refund
 * Endpoint: http://localhost:8083/soap/ValuationProcess
 */
public class ValuationProcessClient {

    private static final String WSDL_URL = "http://localhost:8083/soap/ValuationProcess?wsdl";
    private static final String NAMESPACE = "http://xmlns.oracle.com/LoanOrchestration/ValuationProcess";
    private static final String SERVICE_NAME = "valuationprocess_client_ep";

    private final ValuationProcessPort port;

    public ValuationProcessClient() throws Exception {
        URL wsdlURL = new URL(WSDL_URL);
        QName serviceName = new QName(NAMESPACE, SERVICE_NAME);
        Service service = Service.create(wsdlURL, serviceName);
        this.port = service.getPort(ValuationProcessPort.class);
    }

    public ValuationProcessClient(String wsdlUrl) throws Exception {
        URL wsdlURL = new URL(wsdlUrl);
        QName serviceName = new QName(NAMESPACE, SERVICE_NAME);
        Service service = Service.create(wsdlURL, serviceName);
        this.port = service.getPort(ValuationProcessPort.class);
    }

    /**
     * Calls the SOA Suite ValuationProcess.appraise operation.
     * Returns property appraisal value.
     */
    public ValuationResponse appraise(ValuationRequest request) {
        System.out.println("[ValuationProcessClient] Calling SOA Suite: appraise");
        System.out.println("[ValuationProcessClient] WSDL: " + WSDL_URL);
        System.out.println("[ValuationProcessClient] Property: " + request.getPropertyAddress());

        ValuationResponse response = port.appraise(request);

        System.out.println("[ValuationProcessClient] Appraised Value: $" + response.getAppraisedValue());
        return response;
    }

    /**
     * Calls the SOA Suite ValuationProcess.refund operation.
     * Processes appraisal fee refund (used in saga compensation).
     */
    public RefundResponse refund(RefundRequest request) {
        System.out.println("[ValuationProcessClient] Calling SOA Suite: refund");
        System.out.println("[ValuationProcessClient] WSDL: " + WSDL_URL);
        System.out.println("[ValuationProcessClient] Property: " + request.getPropertyAddress());

        RefundResponse response = port.refund(request);

        System.out.println("[ValuationProcessClient] Refund processed: " + response.getMessage());
        return response;
    }

    public static void main(String[] args) {
        System.out.println("=========================================================================");
        System.out.println("     VALUATION PROCESS CLIENT - Calling SOA Suite via WSDL");
        System.out.println("=========================================================================");

        try {
            ValuationProcessClient client = new ValuationProcessClient();

            // Test appraise
            System.out.println("\n--- TEST: Property Appraisal ---");
            ValuationResponse response = client.appraise(
                new ValuationRequest("123 Main St, McLean, VA", 400000.0)
            );
            System.out.println("[RESULT] Appraised Value: $" + response.getAppraisedValue());

            // Test refund
            System.out.println("\n--- TEST: Appraisal Refund ---");
            RefundResponse refundResponse = client.refund(
                new RefundRequest("123 Main St, McLean, VA")
            );
            System.out.println("[RESULT] " + refundResponse.getMessage());

        } catch (Exception e) {
            System.err.println("[ValuationProcessClient] Error: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
