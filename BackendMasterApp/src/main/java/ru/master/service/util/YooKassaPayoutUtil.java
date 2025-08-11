package ru.master.service.util;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import org.apache.http.client.methods.CloseableHttpResponse;
import org.apache.http.client.methods.HttpPost;
import org.apache.http.entity.StringEntity;
import org.apache.http.impl.client.CloseableHttpClient;
import org.apache.http.impl.client.HttpClients;
import org.apache.http.util.EntityUtils;
import org.springframework.http.HttpHeaders;

import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.UUID;

public class YooKassaPayoutUtil {

    private static final String YOOKASSA_PAYOUT_URL = "https://api.yookassa.ru/v3/payouts";

    public static String createPayout(String shopId, String secretKey, BigDecimal amount, String cardNumber) throws Exception {
        CloseableHttpClient httpClient = HttpClients.createDefault();
        HttpPost httpPost = new HttpPost(YOOKASSA_PAYOUT_URL);

        // Авторизация
        String auth = shopId + ":" + secretKey;
        String encodedAuth = Base64.getEncoder().encodeToString(auth.getBytes());
        httpPost.setHeader(HttpHeaders.AUTHORIZATION, "Basic " + encodedAuth);
        httpPost.setHeader("Idempotence-Key", UUID.randomUUID().toString());
        httpPost.setHeader(HttpHeaders.CONTENT_TYPE, "application/json");

        // Создаем JSON тело
        ObjectMapper objectMapper = new ObjectMapper();
        ObjectNode root = objectMapper.createObjectNode();
        
        // Узел amount
        ObjectNode amountNode = objectMapper.createObjectNode();
        amountNode.put("value", amount.toString());
        amountNode.put("currency", "RUB");
        root.set("amount", amountNode);
        
        // Узел payout_destination_data
        ObjectNode destinationNode = objectMapper.createObjectNode();
        destinationNode.put("type", "bank_card");
        
        // Узел card
        ObjectNode cardNode = objectMapper.createObjectNode();
        cardNode.put("number", cardNumber);
        destinationNode.set("card", cardNode);
        
        root.set("payout_destination_data", destinationNode);

        // Устанавливаем тело запроса
        httpPost.setEntity(new StringEntity(root.toString(), StandardCharsets.UTF_8));

        try (CloseableHttpResponse response = httpClient.execute(httpPost)) {
            String responseBody = EntityUtils.toString(response.getEntity());
            if (response.getStatusLine().getStatusCode() == 200) {
                return objectMapper.readTree(responseBody).path("id").asText();
            } else {
                throw new Exception("Failed to create payout: " + responseBody);
            }
        }
    }
}