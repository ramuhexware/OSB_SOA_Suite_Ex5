package com.freddiemac.loanorchestration.clients;

import javax.xml.namespace.QName;
import javax.xml.ws.Service;
import java.net.URL;

import com.freddiemac.loanorchestration.notification.NotificationProcessPort;
import com.freddiemac.loanorchestration.notification.types.NotificationRequest;
import com.freddiemac.loanorchestration.notification.types.NotificationResponse;

/**
 * JAX-WS client that calls NotificationProcess SOA composite via WSDL.
 * Provides notification/email services for loan decisions.
 *
 * WSDL Contract: soa-notification-composite/NotificationProcess.wsdl
 * Service: notificationprocess_client_ep
 * PortType: NotificationProcess
 * Operation: processNotification
 * Endpoint: http://localhost:8086/soap/NotificationProcess
 */
public class NotificationProcessClient {

    private static final String WSDL_URL = "http://localhost:8086/soap/NotificationProcess?wsdl";
    private static final String NAMESPACE = "http://xmlns.oracle.com/LoanOrchestration/NotificationProcess";
    private static final String SERVICE_NAME = "notificationprocess_client_ep";

    private final NotificationProcessPort port;

    public NotificationProcessClient() throws Exception {
        URL wsdlURL = new URL(WSDL_URL);
        QName serviceName = new QName(NAMESPACE, SERVICE_NAME);
        Service service = Service.create(wsdlURL, serviceName);
        this.port = service.getPort(NotificationProcessPort.class);
    }

    public NotificationProcessClient(String wsdlUrl) throws Exception {
        URL wsdlURL = new URL(wsdlUrl);
        QName serviceName = new QName(NAMESPACE, SERVICE_NAME);
        Service service = Service.create(wsdlURL, serviceName);
        this.port = service.getPort(NotificationProcessPort.class);
    }

    /**
     * Calls the SOA Suite NotificationProcess.processNotification operation.
     * Sends notification to applicant about loan decision.
     */
    public NotificationResponse processNotification(NotificationRequest request) {
        System.out.println("[NotificationProcessClient] Calling SOA Suite: processNotification");
        System.out.println("[NotificationProcessClient] WSDL: " + WSDL_URL);
        System.out.println("[NotificationProcessClient] Loan ID: " + request.getLoanId());
        System.out.println("[NotificationProcessClient] Applicant: " + request.getApplicantName());
        System.out.println("[NotificationProcessClient] Decision: " + request.getDecision());

        NotificationResponse response = port.processNotification(request);

        System.out.println("[NotificationProcessClient] Notification sent: " + response.getMessage());
        return response;
    }

    public static void main(String[] args) {
        System.out.println("=========================================================================");
        System.out.println("     NOTIFICATION PROCESS CLIENT - Calling SOA Suite via WSDL");
        System.out.println("=========================================================================");

        try {
            NotificationProcessClient client = new NotificationProcessClient();

            System.out.println("\n--- TEST: Send Approval Notification ---");
            NotificationResponse response = client.processNotification(
                new NotificationRequest(1001L, "John Doe", "APPROVED")
            );
            System.out.println("[RESULT] " + response.getMessage());

        } catch (Exception e) {
            System.err.println("[NotificationProcessClient] Error: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
