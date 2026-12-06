package com.baeldung.quarkus4.covers;

import jakarta.inject.Inject;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;

import java.io.IOException;
import java.util.concurrent.CompletionStage;

@Path("/covers")
public class CoverResource {

    @Inject
    CoverService covers;

    @GET
    @Path("/{isbn}")
    @Produces("image/jpeg")
    public CompletionStage<byte[]> cover(@PathParam("isbn") String isbn) throws IOException, InterruptedException {
        return covers.fetchCover(isbn);
    }
}
