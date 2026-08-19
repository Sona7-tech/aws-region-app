package com.sona.aws_region_app;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

@RestController
public class RegionController {

    private final HttpClient client = HttpClient.newHttpClient();

    @GetMapping("/")
    public String instanceInfo() {
        try {
            HttpRequest tokenRequest = HttpRequest.newBuilder()
                    .uri(URI.create("http://169.254.169.254/latest/api/token"))
                    .header("X-aws-ec2-metadata-token-ttl-seconds", "21600")
                    .PUT(HttpRequest.BodyPublishers.noBody())
                    .build();

            String token = client.send(
                    tokenRequest,
                    HttpResponse.BodyHandlers.ofString()
            ).body();

            HttpRequest azRequest = HttpRequest.newBuilder()
                    .uri(URI.create(
                            "http://169.254.169.254/latest/meta-data/placement/availability-zone"
                    ))
                    .header("X-aws-ec2-metadata-token", token)
                    .GET()
                    .build();

            String availabilityZone = client.send(
                    azRequest,
                    HttpResponse.BodyHandlers.ofString()
            ).body();

            String region = availabilityZone.substring(
                    0, availabilityZone.length() - 1
            );

            return """
                    <h1>AWS Region Application</h1>
                    <p><b>Region:</b> %s</p>
                    <p><b>Availability Zone:</b> %s</p>
                    """.formatted(region, availabilityZone);

        } catch (Exception exception) {
            return """
                    <h1>AWS Region Application</h1>
                    <p>Run this application on an EC2 instance to view its Region and Availability Zone.</p>
                    """;
        }
    }
}