package com.files.service;

import com.google.gson.JsonObject;
import com.google.gson.JsonArray;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;

public final class EmailService {

    private static final HttpClient CLIENT =
        HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(15))
            .build();

    private EmailService() {
    }

    public static void sendEmail(
            String to,
            String subject,
            String message) throws IOException {

        String apiKey = System.getenv("BREVO_API_KEY");
        String senderEmail = System.getenv("BREVO_SENDER_EMAIL");
        String senderName = System.getenv("BREVO_SENDER_NAME");

        if (apiKey == null || apiKey.isBlank()
                || senderEmail == null || senderEmail.isBlank()) {
            throw new IOException(
                "Brevo configuration is missing."
            );
        }

        if (senderName == null || senderName.isBlank()) {
            senderName = "Tour and Travel";
        }

        JsonObject sender = new JsonObject();
        sender.addProperty("email", senderEmail);
        sender.addProperty("name", senderName);

        JsonObject recipient = new JsonObject();
        recipient.addProperty("email", to);

        JsonArray recipients = new JsonArray();
        recipients.add(recipient);

        JsonObject body = new JsonObject();
        body.add("sender", sender);
        body.add("to", recipients);
        body.addProperty("subject", subject);
        body.addProperty("textContent", message);

        HttpRequest request = HttpRequest.newBuilder()
            .uri(URI.create(
                "https://api.brevo.com/v3/smtp/email"
            ))
            .timeout(Duration.ofSeconds(30))
            .header("api-key", apiKey)
            .header("Content-Type", "application/json")
            .header("Accept", "application/json")
            .POST(HttpRequest.BodyPublishers.ofString(
                body.toString()
            ))
            .build();

        try {
            HttpResponse<String> response = CLIENT.send(
                request,
                HttpResponse.BodyHandlers.ofString()
            );

            if (response.statusCode() < 200
                    || response.statusCode() >= 300) {
                throw new IOException(
                    "Email delivery failed. HTTP status: "
                    + response.statusCode()
                );
            }

            System.out.println("Email accepted by Brevo.");

        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IOException("Email interrupted.", e);
        }
    }
}
