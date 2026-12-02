package com.baeldung.quarkus4.notification;

import com.baeldung.quarkus4.library.Book;
import io.quarkus.arc.profile.IfBuildProfile;
import io.quarkus.mailer.Mail;
import io.quarkus.mailer.Mailer;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;

@IfBuildProfile("prod")
@ApplicationScoped
public class EmailBookNotifier implements BookNotifier {

    @Inject
    Mailer mailer;

    @Override
    public void bookAdded(Book book) {
        mailer.send(Mail.withText("librarian@baeldung.com",
          "New book", "New book: " + book.getTitle()));
    }
}
