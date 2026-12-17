package com.baeldung.quarkus4.library;

import io.quarkus.logging.Log;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.context.Eager;
import jakarta.inject.Inject;

@Eager
@ApplicationScoped
public class CatalogWarmer {

    @Inject
    CatalogWarmer(BookRepository books) {
        Log.infof("Catalog contains %d books", books.count());
    }
}
