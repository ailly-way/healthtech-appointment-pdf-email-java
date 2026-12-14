package com.example.healthtech;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.Base64;

public final class InfraiEmailClient {
    private final HttpClient http;
    private final String key;

    public InfraiEmailClient() {
        this(HttpClient.newHttpClient(), System.getenv("INFRAI_API_KEY"));
    }

    InfraiEmailClient(HttpClient http, String key) {
        this.http = http;
        this.key = key;
    }

    public String send(String to, String subject, String body, byte[] pdf) throws IOException, InterruptedException {
        if (key == null || key.isBlank()) throw new IllegalStateException("INFRAI_API_KEY is required");
        String payload = "{\"to\":\"" + json(to) + "\",\"subject\":\"" + json(subject)
                + "\",\"body\":\"" + json(body + "\nPDF bytes: " + Base64.getEncoder().encodeToString(pdf)) + "\"}";
        for (int attempt = 0; attempt < 4; attempt++) {
            HttpRequest request = HttpRequest.newBuilder(URI.create("https://api.infrai.cc/v1/email/send"))
                    .timeout(Duration.ofSeconds(20)).header("Authorization", "Bearer " + key)
                    .header("Content-Type", "application/json").method("POST", HttpRequest.BodyPublishers.ofString(payload)).build();
            HttpResponse<String> response = http.send(request, HttpResponse.BodyHandlers.ofString());
            String envelope = response.body();
            boolean ok = envelope.contains("\"ok\":true");
            if (response.statusCode() == 429 && attempt < 3) {
                Thread.sleep(retryDelay(response, attempt));
                continue;
            }
            if (!ok) throw new IOException("Infrai email rejected: " + envelope);
            if (response.statusCode() >= 400) throw new IOException("Infrai email request failed: " + response.statusCode());
            return extract(envelope, "message_id");
        }
        throw new IOException("email request did not complete");
    }

    private long retryDelay(HttpResponse<String> response, int attempt) {
        return response.headers().firstValue("Retry-After").map(value -> {
            try { return Long.parseLong(value) * 1000L; } catch (NumberFormatException ignored) { return 250L << attempt; }
        }).orElse(250L << attempt);
    }

    private String extract(String json, String field) {
        String marker = "\"" + field + "\":\"";
        int start = json.indexOf(marker);
        if (start < 0) return "unknown";
        start += marker.length();
        int end = json.indexOf('"', start);
        return end < 0 ? "unknown" : json.substring(start, end);
    }

    private String json(String value) { return value.replace("\\", "\\\\").replace("\"", "\\\"").replace("\n", "\\n"); }
}
