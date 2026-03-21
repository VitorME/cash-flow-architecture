package com.vitorme.transaction.application.adapter;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatusCode;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import com.vitorme.transaction.core.model.TransactionEvent;
import com.vitorme.transaction.core.port.TransactionNotifier;

import lombok.extern.slf4j.Slf4j;

@Slf4j
@Component
public class TransactionWebhookNotifier implements TransactionNotifier {

    private String webhookUrl;

    private final RestClient restClient;

    public TransactionWebhookNotifier(
        RestClient.Builder builder,
        @Value("${integration.consolidation.webhook-url}") String webhookUrl
    ) {
        this.restClient = builder.baseUrl(webhookUrl).build();
        this.webhookUrl = webhookUrl;
    }

    @Override
    public boolean notify(TransactionEvent event) {
        try {
            log.debug("Sending webhook to {} with payload: {}", webhookUrl, event);
            restClient.post()
                .uri("")
                .body(event)
                .retrieve()
                .onStatus(HttpStatusCode::isError, (request, response) -> {
                    throw new RuntimeException("Webhook failed with status: " + response.getStatusCode());
                })
                .toBodilessEntity();
            log.debug("Webhook sent successfully to {}", webhookUrl);
            return true;

        } catch (Exception ex) {
            log.warn("Error sending webhook to {}: {} (retrying later...)", webhookUrl, ex.getMessage());
            return false;
        }
    }

}
