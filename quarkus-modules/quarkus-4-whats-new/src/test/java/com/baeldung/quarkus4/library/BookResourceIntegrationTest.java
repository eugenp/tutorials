package com.baeldung.quarkus4.library;

import io.quarkus.test.junit.QuarkusTest;
import io.restassured.http.ContentType;
import org.junit.jupiter.api.Test;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.everyItem;
import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.notNullValue;

@QuarkusTest
class BookResourceIntegrationTest {

    @Test
    void givenValidBook_whenCreatingBook_thenCreated() {
        given().contentType(ContentType.JSON)
          .body("""
            { "title": "Dune", "author": "Frank Herbert", "pages": 412, "publishedOn": "1965-08-01" }
            """)
          .when().post("/books")
          .then().statusCode(201)
          .body("id", notNullValue())
          .body("title", is("Dune"));
    }

    @Test
    void givenBookOfAuthor_whenFilteringByAuthor_thenOnlyBooksOfThatAuthor() {
        given().contentType(ContentType.JSON)
          .body("""
            { "title": "Emma", "author": "Jane Austen", "pages": 474 }
            """)
          .when().post("/books")
          .then().statusCode(201);

        given().queryParam("author", "Jane Austen")
          .when().get("/books")
          .then().statusCode(200)
          .body("title", hasItem("Emma"))
          .body("author", everyItem(is("Jane Austen")));
    }

    @Test
    void givenNullForPrimitiveField_whenCreatingBook_thenBadRequest() {
        given().contentType(ContentType.JSON)
          .body("""
            { "title": "Dune", "author": "Frank Herbert", "pages": null }
            """)
          .when().post("/books")
          .then().statusCode(400);
    }

    @Test
    void givenTrailingTokens_whenCreatingBook_thenBadRequest() {
        given().contentType(ContentType.JSON)
          .body("""
            { "title": "Dune" } this-is-the-trailing-token
            """)
          .when().post("/books")
          .then().statusCode(400);
    }
}
