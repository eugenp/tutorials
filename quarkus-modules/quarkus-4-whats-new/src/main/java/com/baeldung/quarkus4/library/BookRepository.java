package com.baeldung.quarkus4.library;

import io.quarkus.data.hibernate.RecordRepository;
import jakarta.data.repository.Find;
import jakarta.data.repository.Query;
import jakarta.data.repository.Repository;

import java.util.List;

@Repository
public interface BookRepository extends RecordRepository<Book> {

    @Find
    List<Book> findByAuthor(String author);

    @Query("from Book order by title")
    List<Book> findAllSortedByTitle();

    @Query("select count(b) from Book b")
    long countBooks();
}
