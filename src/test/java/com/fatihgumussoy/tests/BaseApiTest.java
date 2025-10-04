package com.fatihgumussoy.tests;

import com.fatihgumussoy.api.config.Config;
import io.restassured.RestAssured;
import org.junit.jupiter.api.BeforeAll;

public abstract class BaseApiTest {

    @BeforeAll
    public static void setup(){
        boolean useMock = Boolean.parseBoolean(System.getProperty("useMock", "false"));
        if (useMock) {
            RestAssured.baseURI = "http://localhost:8089";
        } else {
            RestAssured.baseURI = Config.BASE_URL;
        }
        RestAssured.enableLoggingOfRequestAndResponseIfValidationFails();
    }

    protected static boolean isCrudAllowedStatus(int status) {
        return status == 200 || status == 201 || status == 204;
    }

    protected static void assumeCrudAllowedOrSkip(int status, String body, String ctx) {
        org.junit.jupiter.api.Assumptions.assumeTrue(
            isCrudAllowedStatus(status),
            "Env blocks " + ctx + ". Status: " + status + " Body: " + body
        );
    }
}
