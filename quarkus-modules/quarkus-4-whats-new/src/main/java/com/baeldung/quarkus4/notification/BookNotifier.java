package com.baeldung.quarkus4.notification;

import com.baeldung.quarkus4.library.Book;

public interface BookNotifier {

    void bookAdded(Book book);
}
