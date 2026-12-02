package com.baeldung.quarkus4.notification;

import com.baeldung.quarkus4.library.Book;
import io.quarkus.logging.Log;
import jakarta.annotation.Priority;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.inject.Reserve;
import jakarta.enterprise.inject.Typed;

@ApplicationScoped
@Typed(BookNotifier.class)
@Reserve
@Priority(0)
public class LoggingBookNotifier implements BookNotifier {

    @Override
    public void bookAdded(Book book) {
        Log.infof("New book: %s", book.getTitle());
    }
}
