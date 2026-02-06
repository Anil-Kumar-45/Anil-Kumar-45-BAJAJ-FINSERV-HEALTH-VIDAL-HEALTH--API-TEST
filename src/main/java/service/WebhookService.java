package service;

import model.*;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

@Service
public class WebhookService {

    private final RestTemplate restTemplate = new RestTemplate();

    public void executeFlow() {

        String generateUrl = "https://bfhldevapigw.healthrx.co.in/hiring/generateWebhook/JAVA";

        GenerateWebhookRequest request =
                new GenerateWebhookRequest("John Doe", "REG12347", "john@example.com");

        ResponseEntity<GenerateWebhookResponse> response =
                restTemplate.postForEntity(generateUrl, request, GenerateWebhookResponse.class);

        String webhookUrl = response.getBody().getWebhook();
        String accessToken = response.getBody().getAccessToken();

        System.out.println("Webhook URL: " + webhookUrl);
        System.out.println("Access Token received");

        String finalQuery =  solveQuestion1();

        sendFinalQuery(webhookUrl, accessToken, finalQuery);
    }

    private void sendFinalQuery(String webhookUrl, String token, String finalQuery) {

        HttpHeaders headers = new HttpHeaders();
        headers.set("Authorization", token);
        headers.setContentType(MediaType.APPLICATION_JSON);

        FinalQueryRequest body = new FinalQueryRequest(finalQuery);
        HttpEntity<FinalQueryRequest> entity = new HttpEntity<>(body, headers);

        restTemplate.postForEntity(webhookUrl, entity, String.class);

        System.out.println("Final SQL query submitted successfully!");
    }

    //I solve  Question 2 Even SQL as my last two digits of your regNo is even
    private String solveQuestion1() {
        return "WITH HighEarners AS ( SELECT DISTINCT e.EMP_ID, e.FIRST_NAME, "
        		+ "e.LAST_NAME, e.DOB, e.DEPARTMENT FROM EMPLOYEE e JOIN PAYMENTS p ON e.EMP_ID = p.EMP_ID "
        		+ "WHERE p.AMOUNT > 70000 ), "
        		+ "RankedEmployees AS ( SELECT d.DEPARTMENT_ID, d.DEPARTMENT_NAME, he.EMP_ID, he.FIRST_NAME, "
        		+ "he.LAST_NAME, he.DOB, ROW_NUMBER() OVER (PARTITION BY d.DEPARTMENT_ID ORDER BY he.EMP_ID) "
        		+ "AS rn FROM HighEarners he JOIN DEPARTMENT d ON he.DEPARTMENT = d.DEPARTMENT_ID ) "
        		+ "SELECT d.DEPARTMENT_NAME, ROUND(AVG(EXTRACT(YEAR FROM AGE(CURRENT_DATE, he.DOB))), 2) AS AVERAGE_AGE, "
        		+ "STRING_AGG(he.FIRST_NAME || ' ' || he.LAST_NAME, ', ' ORDER BY he.EMP_ID) "
        		+ "AS EMPLOYEE_LIST FROM RankedEmployees he JOIN DEPARTMENT d ON he.DEPARTMENT_ID = d.DEPARTMENT_ID "
        		+ "WHERE he.rn <= 10 GROUP BY d.DEPARTMENT_ID, d.DEPARTMENT_NAME ORDER BY d.DEPARTMENT_ID DESC;";
        
        
    }

}
