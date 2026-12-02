package com.baeldung.quarkus4.library;

import io.micrometer.observation.annotation.Observed;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;

import java.util.stream.Collectors;

@ApplicationScoped
public class CatalogExporter {

    @Inject
    BookRepository books;

    @Observed(name = "books.export", contextualName = "export-books")
    public String exportCsv() {
        return books.findAllSortedByTitle()
          .stream()
          .map(book -> book.getTitle() + ";" + book.getAuthor())
          .collect(Collectors.joining("\n"));
    }
}
