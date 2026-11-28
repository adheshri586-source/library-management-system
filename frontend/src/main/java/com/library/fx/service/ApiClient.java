package com.library.fx.service;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;

public class ApiClient {
    private final HttpClient httpClient;
    private final ObjectMapper objectMapper;
    private final String baseUrl;

    public ApiClient() {
        String envUrl = System.getenv("LIBRARY_API_URL");
        this.baseUrl = (envUrl != null && !envUrl.isBlank()) ? envUrl : "http://localhost:8080/api";
        this.httpClient = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(10))
                .build();
        this.objectMapper = new ObjectMapper();
        this.objectMapper.registerModule(new JavaTimeModule());
        this.objectMapper.disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);
    }

    public <T> T get(String path, Class<T> responseType) {
        return send("GET", path, null, responseType, null);
    }

    public <T> T get(String path, TypeReference<T> typeReference) {
        return send("GET", path, null, null, typeReference);
    }

    public <T> T post(String path, Object body, Class<T> responseType) {
        return send("POST", path, body, responseType, null);
    }

    public <T> T put(String path, Object body, Class<T> responseType) {
        return send("PUT", path, body, responseType, null);
    }

    public <T> T patch(String path, Object body, Class<T> responseType) {
        return send("PATCH", path, body, responseType, null);
    }

    public void delete(String path) {
        send("DELETE", path, null, Void.class, null);
    }

    private <T> T send(String method, String path, Object body, Class<T> responseType, TypeReference<T> typeRef) {
        try {
            HttpRequest.Builder builder = HttpRequest.newBuilder()
                    .uri(URI.create(baseUrl + path))
                    .timeout(Duration.ofSeconds(20))
                    .header("Content-Type", "application/json");

            String token = SessionManager.getInstance().getToken();
            if (token != null && !token.isBlank()) {
                builder.header("Authorization", "Bearer " + token);
            }

            if (body != null) {
                String json = objectMapper.writeValueAsString(body);
                builder.method(method, HttpRequest.BodyPublishers.ofString(json));
            } else if ("POST".equals(method) || "PUT".equals(method) || "PATCH".equals(method)) {
                builder.method(method, HttpRequest.BodyPublishers.noBody());
            } else {
                builder.method(method, HttpRequest.BodyPublishers.noBody());
            }

            HttpResponse<String> response = httpClient.send(builder.build(), HttpResponse.BodyHandlers.ofString());
            int status = response.statusCode();

            if (status >= 400) {
                String message = extractErrorMessage(response.body(), status);
                throw new ApiException(status, message);
            }

            if (responseType == Void.class || response.body() == null || response.body().isBlank()) {
                return null;
            }
            if (typeRef != null) {
                return objectMapper.readValue(response.body(), typeRef);
            }
            return objectMapper.readValue(response.body(), responseType);
        } catch (ApiException e) {
            throw e;
        } catch (Exception e) {
            throw new ApiException(0, "Network error: " + e.getMessage());
        }
    }

    private String extractErrorMessage(String body, int status) {
        try {
            if (body != null && !body.isBlank()) {
                JsonNode node = objectMapper.readTree(body);
                if (node.hasNonNull("message")) {
                    return node.get("message").asText();
                }
            }
        } catch (Exception ignored) {
        }
        return "Request failed with HTTP " + status;
    }
}
