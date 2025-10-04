package com.fatihgumussoy.tests.authors;

import com.fatihgumussoy.api.models.Author;
import com.fatihgumussoy.api.util.DataGen;
import com.fatihgumussoy.tests.BaseApiTest;
import com.fatihgumussoy.tests.support.MockServerExtension;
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
@Feature("Authors")
@Owner("Fatih Gumussoy")
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
@ExtendWith(MockServerExtension.class)
public class AuthorsApiTest extends BaseApiTest {

    private static int createdId;
    private static final int BOOK_ID_FOR_AUTHOR = 1;

    @Test
    @Tag("smoke")
    @Order(1)
    void getAllAuthors(){
        given()
        .when()
            .get("/api/v1/Authors")
        .then()
            .statusCode(200)
            .body("$", not(empty()));
    }

    @Test
    @Tag("crud")
    @Order(2)
    void createAuthorAndGetById(){
        int id = DataGen.randomId();

        Author payload = new Author(
                id,
                BOOK_ID_FOR_AUTHOR,
                DataGen.randomName(),
                DataGen.randomName()
        );

        var resp = given()
            .contentType("application/json")
            .body(payload)
        .when()
            .post("/api/v1/Authors")
        .then()
            .log().ifValidationFails()
            .extract().response();

        assumeCrudAllowedOrSkip(resp.statusCode(), resp.asString(), "Author creation");

        createdId = resp.jsonPath().getInt("id");

        given()
        .when()
            .get("/api/v1/Authors/{id}", createdId)
        .then()
            .statusCode(200)
            .body("id", is(createdId));
    }

    @Test
    @Tag("crud")
    @Order(3)
    @Severity(SeverityLevel.CRITICAL)
    @Description("PUT /Authors/{id} updates an existing author")
    void updateAuthor(){
        Assumptions.assumeTrue(createdId > 0, "CreatedId must be set");

        Author update = new Author(
                createdId,
                BOOK_ID_FOR_AUTHOR,
                "Updated-" + DataGen.randomName(),
                "Updated-" + DataGen.randomName()
        );

        var resp = given()
            .contentType("application/json")
            .body(update)
        .when()
            .put("/api/v1/Authors/{id}", createdId)
        .then()
            .log().ifValidationFails()
            .extract().response();

        assumeCrudAllowedOrSkip(resp.statusCode(), resp.asString(), "Author update");
    }

    @Test
    @Tag("smoke")
    @Order(4)
    @Severity(SeverityLevel.NORMAL)
    @Description("Edge: GET /Authors/{id} with non-existing id returns 404 or empty")
    void getNonExistingReturns404OrEmpty(){
        int nonExisting = 88888888;
        int status = given().when().get("/api/v1/Authors/{id}", nonExisting).then().extract().statusCode();
        Assertions.assertTrue(status == 404 || status == 200);
    }

    @Test
    @Tag("crud")
    @Order(5)
    @Severity(SeverityLevel.CRITICAL)
    @Description("DELETE /Authors/{id} removes the created author")
    void deleteAuthor(){
        Assumptions.assumeTrue(createdId > 0, "CreatedId must be set");

        var resp = given()
        .when()
            .delete("/api/v1/Authors/{id}", createdId)
        .then()
            .log().ifValidationFails()
            .extract().response();

        assumeCrudAllowedOrSkip(resp.statusCode(), resp.asString(), "Author delete");
    }
}
