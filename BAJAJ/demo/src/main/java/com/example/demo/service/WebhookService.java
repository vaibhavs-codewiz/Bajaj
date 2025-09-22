package com.example.demo.service;

import com.example.demo.model.WebhookRequest;
import com.example.demo.model.WebhookResponse;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.HashMap;
import java.util.Map;

@Service
public class WebhookService {

    private static final String GENERATE_WEBHOOK_URL =
            "https://bfhldevapigw.healthrx.co.in/hiring/generateWebhook/JAVA";

    public void startProcess() {
        System.out.println("Starting process: Generating webhook...");

        RestTemplate restTemplate = new RestTemplate();

        // Prepare request body
        WebhookRequest request = new WebhookRequest(
                "Vaibhav Sharma ",
                "0105CS221216",
                "vaibhavsharma00721@gmail.com"
        );

        // Set headers
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);

        HttpEntity<WebhookRequest> entity = new HttpEntity<>(request, headers);

        // Make POST call to generate webhook
        ResponseEntity<WebhookResponse> response = restTemplate.exchange(
                GENERATE_WEBHOOK_URL,
                HttpMethod.POST,
                entity,
                WebhookResponse.class
        );

        if (response.getStatusCode() == HttpStatus.OK) {
            WebhookResponse webhookResponse = response.getBody();
            if (webhookResponse != null) {
                System.out.println(" Webhook URL: " + webhookResponse.getWebhook());
                System.out.println(" Access Token: " + webhookResponse.getAccessToken());

                // Determine SQL query based on last two digits of regNo
                String regNo = request.getRegNo();
                String lastTwoStr = regNo.substring(regNo.length() - 2);
                int lastTwo = Integer.parseInt(lastTwoStr);
                String sqlQuery;
                if (lastTwo % 2 == 1) {
                    // Odd: Question 1 - Count younger employees in same department
                    sqlQuery = "SELECT " +
                            "    e1.EMP_ID, " +
                            "    e1.FIRST_NAME, " +
                            "    e1.LAST_NAME, " +
                            "    d.DEPARTMENT_NAME, " +
                            "    COUNT(e2.EMP_ID) AS YOUNGER_EMPLOYEES_COUNT " +
                            "FROM EMPLOYEE e1 " +
                            "JOIN DEPARTMENT d " +
                            "    ON e1.DEPARTMENT = d.DEPARTMENT_ID " +
                            "LEFT JOIN EMPLOYEE e2 " +
                            "    ON e1.DEPARTMENT = e2.DEPARTMENT " +
                            "    AND e2.DOB > e1.DOB " +
                            "GROUP BY " +
                            "    e1.EMP_ID, " +
                            "    e1.FIRST_NAME, " +
                            "    e1.LAST_NAME, " +
                            "    d.DEPARTMENT_NAME " +
                            "ORDER BY e1.EMP_ID DESC;";
                } else {
                    // Even: Question 2 - Placeholder (replace with actual query, e.g., involving PAYMENTS table)
                    sqlQuery = "YOUR_Q2_SQL_QUERY_HERE; // e.g., SELECT ... FROM PAYMENTS ...";
                }

                // Prepare submission to the returned webhook URL
                String webhookUrl = webhookResponse.getWebhook();
                HttpHeaders webhookHeaders = new HttpHeaders();
                webhookHeaders.setContentType(MediaType.APPLICATION_JSON);
                webhookHeaders.set("Authorization", webhookResponse.getAccessToken());

                Map<String, String> body = new HashMap<>();
                body.put("finalQuery", sqlQuery);

                HttpEntity<Map<String, String>> webhookEntity = new HttpEntity<>(body, webhookHeaders);

                // Submit the query
                try {
                    ResponseEntity<String> submitResponse = restTemplate.postForEntity(webhookUrl, webhookEntity, String.class);
                    System.out.println(" Submission Response Status: " + submitResponse.getStatusCode());
                    System.out.println("Submission Response Body: " + submitResponse.getBody());
                } catch (Exception e) {
                    System.err.println(" Error submitting SQL query: " + e.getMessage());
                }
            }
        } else {
            System.out.println("Failed to generate webhook. Status: " + response.getStatusCode());
        }
    }
}