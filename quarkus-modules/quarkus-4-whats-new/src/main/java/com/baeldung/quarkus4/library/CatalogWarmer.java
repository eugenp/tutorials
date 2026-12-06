package com.baeldung.quarkus4.library;

import io.quarkus.logging.Log;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.context.Eager;

@Eager
@ApplicationScoped
public class CatalogWarmer {

    CatalogWarmer(BookRepository books) {
        Log.infof("Catalog contains %d books", books.count());
    }
}
