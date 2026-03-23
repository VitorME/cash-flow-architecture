package com.vitorme.transaction.application.adapter;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatusCode;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import com.vitorme.transaction.core.model.TransactionEvent;
import com.vitorme.transaction.core.port.TransactionNotifier;
import com.vitorme.transaction.infrastructure.web.handler.FakeJwtAuthHandler;

import lombok.extern.slf4j.Slf4j;

@Slf4j
@Component
public class TransactionWebhookNotifier implements TransactionNotifier {

    private static final String JWT_MOCK = "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJzdWIiOiJleGFtcGxlIiwicm9sZXMiOlsiVFhOX1ZJRVdFUiIsIlRYTl9FRElUT1IiLCJEQ0JfVklFV0VSIl19.AftJJF7k6xbXmBz-Qi-VxI27vsrMT_hYKfgbWBWiKjE";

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
                .header(getAuthHeaderName(), getAuthHeaderValue())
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

    protected String getAuthHeaderName() {
        return FakeJwtAuthHandler.HEADER_NAME;
    }

    protected String getAuthHeaderValue() {
        return String.format("%s%s", FakeJwtAuthHandler.HEADER_PREFIX, JWT_MOCK);
    }

}
