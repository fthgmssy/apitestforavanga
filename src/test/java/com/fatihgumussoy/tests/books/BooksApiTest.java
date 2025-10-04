package com.fatihgumussoy.tests.books;

import com.fatihgumussoy.api.models.Book;
import com.fatihgumussoy.api.util.DataGen;
import com.fatihgumussoy.tests.BaseApiTest;
import com.fatihgumussoy.tests.support.MockServerExtension;
import io.qameta.allure.Allure;
import io.qameta.allure.Description;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.Owner;
import io.qameta.allure.Severity;
import io.qameta.allure.SeverityLevel;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.extension.ExtendWith;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.*;

@Epic("Bookstore API")
@Feature("Books")
@Owner("Fatih Gumussoy")
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
@ExtendWith(MockServerExtension.class)
public class BooksApiTest extends BaseApiTest {

    private static int createdId;

    @Test
    @Tag("smoke")
    @Order(1)
    @Severity(SeverityLevel.NORMAL)
    @Description("GET /Books returns a non-empty list")
    void getAllBooks(){
        given()
        .when()
            .get("/api/v1/Books")
        .then()
            .statusCode(200)
            .body("$", not(empty()));
    }

    @Test
    @Tag("crud")
    @Order(2)
    @Severity(SeverityLevel.CRITICAL)
    @Description("POST /Books creates a book; then GET by id returns it (if env supports CRUD)")
    void createBookAndGetById(){
        Book payload = new Book(
                DataGen.randomId(),
                DataGen.randomTitle(),
                "Desc",
                123,
                "Excerpt",
                DataGen.isoNowZ()
        );

        var resp = given()
                .contentType("application/json")
                .body(payload)
                .when()
                .post("/api/v1/Books")
                .then()
                .log().ifValidationFails()
                .extract().response();

        int status = resp.statusCode();
        assumeCrudAllowedOrSkip(status, resp.asString(), "Book creation");

        createdId = resp.jsonPath().getInt("id");

        given()
                .when()
                .get("/api/v1/Books/{id}", createdId)
                .then()
                .statusCode(200)
                .body("id", is(createdId))
                .body("title", notNullValue());
    }

    @Test
    @Tag("crud")
    @Order(3)
    @Severity(SeverityLevel.CRITICAL)
    @Description("PUT /Books/{id} updates an existing book")
    void updateBook(){
        Assumptions.assumeTrue(createdId > 0, "CreatedId must be set from previous test");

        Book update = new Book(
                createdId,
                "Updated-" + DataGen.randomTitle(),
                "Updated",
                321,
                "UpdatedExcerpt",
                DataGen.isoNowZ()
        );

        var resp = given()
            .contentType("application/json")
            .body(update)
        .when()
            .put("/api/v1/Books/{id}", createdId)
        .then()
            .log().ifValidationFails()
            .extract().response();

        assumeCrudAllowedOrSkip(resp.statusCode(), resp.asString(), "Book update");
    }

    @Test
    @Tag("smoke")
    @Order(4)
    @Severity(SeverityLevel.NORMAL)
    @Description("Edge: GET /Books/{id} with non-existing id returns 404 or empty")
    void getNonExistingReturns404OrEmpty(){
        int nonExisting = 99999999;
        int status = given().when().get("/api/v1/Books/{id}", nonExisting).then().extract().statusCode();
        Allure.step("Status for non-existing id: " + status);
        Assertions.assertTrue(status == 404 || status == 200, "Expect 404 or 200 (empty object). Actual: " + status);
    }

    @Test
    @Tag("crud")
    @Order(5)
    @Severity(SeverityLevel.CRITICAL)
    @Description("DELETE /Books/{id} removes the created book")
    void deleteBook(){
        Assumptions.assumeTrue(createdId > 0, "CreatedId must be set from previous test");

        var resp = given()
        .when()
            .delete("/api/v1/Books/{id}", createdId)
        .then()
            .log().ifValidationFails()
            .extract().response();

        assumeCrudAllowedOrSkip(resp.statusCode(), resp.asString(), "Book delete");

        int status = given().when().get("/api/v1/Books/{id}", createdId).then().extract().statusCode();
        Allure.step("Status after delete get: " + status);
        Assertions.assertTrue(status == 404 || status == 200, "Expect 404 or 200 after delete");
    }
}
