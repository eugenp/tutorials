package com.baeldung.quarkus4.covers;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.context.AutoClose;
import jakarta.enterprise.inject.Produces;

import java.net.http.HttpClient;

@ApplicationScoped
public class HttpClientProducer {

    @Produces
    @AutoClose
    @ApplicationScoped
    HttpClient httpClient() {
        return HttpClient.newHttpClient();
    }
}
