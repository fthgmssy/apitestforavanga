package com.fatihgumussoy.tests.support;

import com.github.tomakehurst.wiremock.WireMockServer;
import org.junit.jupiter.api.extension.*;

import static com.github.tomakehurst.wiremock.client.WireMock.*;

public class MockServerExtension implements BeforeAllCallback, AfterAllCallback {
    private WireMockServer server;

    @Override
    public void beforeAll(ExtensionContext ctx) {
        boolean useMock = Boolean.parseBoolean(System.getProperty("useMock", "false"));
        if (!useMock) return;

        server = new WireMockServer(8089);
        server.start();
        configureFor("localhost", 8089);

        // ---- BOOKS: LIST ----
        server.stubFor(get(urlEqualTo("/api/v1/Books"))
                .willReturn(aResponse()
                        .withStatus(200)
                        .withHeader("Content-Type", "application/json")
                        .withBody("[{\"id\":111,\"title\":\"Sample1\"},{\"id\":222,\"title\":\"Sample2\"}]")));

        // ---- BOOKS: CRUD ----
        server.stubFor(post(urlEqualTo("/api/v1/Books"))
                .willReturn(aResponse()
                        .withStatus(201)
                        .withHeader("Content-Type", "application/json")
                        .withBody("{\"id\":123456,\"title\":\"CreatedTitle\"}")));

        server.stubFor(get(urlMatching("/api/v1/Books/\\d+"))
                .willReturn(aResponse()
                        .withStatus(200)
                        .withHeader("Content-Type", "application/json")
                        .withBody("{\"id\":123456,\"title\":\"CreatedTitle\"}")));

        server.stubFor(put(urlMatching("/api/v1/Books/\\d+"))
                .willReturn(aResponse().withStatus(200)));

        server.stubFor(delete(urlMatching("/api/v1/Books/\\d+"))
                .willReturn(aResponse().withStatus(204)));

        // ---- AUTHORS: LIST ----
        server.stubFor(get(urlEqualTo("/api/v1/Authors"))
                .willReturn(aResponse()
                        .withStatus(200)
                        .withHeader("Content-Type", "application/json")
                        .withBody("[{\"id\":333,\"firstName\":\"Jane\",\"lastName\":\"Doe\",\"idBook\":1}]")));

        // ---- AUTHORS: CRUD ----
        server.stubFor(post(urlEqualTo("/api/v1/Authors"))
                .willReturn(aResponse()
                        .withStatus(201)
                        .withHeader("Content-Type", "application/json")
                        .withBody("{\"id\":654321,\"firstName\":\"John\",\"lastName\":\"Doe\",\"idBook\":1}")));

        server.stubFor(get(urlMatching("/api/v1/Authors/\\d+"))
                .willReturn(aResponse()
                        .withStatus(200)
                        .withHeader("Content-Type", "application/json")
                        .withBody("{\"id\":654321,\"firstName\":\"John\",\"lastName\":\"Doe\",\"idBook\":1}")));

        server.stubFor(put(urlMatching("/api/v1/Authors/\\d+"))
                .willReturn(aResponse().withStatus(200)));

        server.stubFor(delete(urlMatching("/api/v1/Authors/\\d+"))
                .willReturn(aResponse().withStatus(204)));
    }

    @Override
    public void afterAll(ExtensionContext ctx) {
        if (server != null && server.isRunning()) {
            server.stop();
        }
    }
}
