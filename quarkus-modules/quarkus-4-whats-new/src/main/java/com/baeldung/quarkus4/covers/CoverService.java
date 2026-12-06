package com.baeldung.quarkus4.covers;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import org.eclipse.microprofile.faulttolerance.Asynchronous;
import org.eclipse.microprofile.faulttolerance.Retry;
import org.eclipse.microprofile.faulttolerance.Timeout;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse.BodyHandlers;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionStage;

@ApplicationScoped
public class CoverService {

    private static final String COVER_SERVICE_URL = "https://covers.example.com/";

    @Inject
    HttpClient httpClient;

    @Asynchronous
    @Retry(maxRetries = 2)
    @Timeout(2000)
    public CompletionStage<byte[]> fetchCover(String isbn) throws IOException, InterruptedException {
        var request = HttpRequest.newBuilder(URI.create(COVER_SERVICE_URL + isbn)).build();
        return CompletableFuture.completedFuture(
          httpClient.send(request, BodyHandlers.ofByteArray()).body());
    }
}
