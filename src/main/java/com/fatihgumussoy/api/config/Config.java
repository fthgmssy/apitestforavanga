package com.fatihgumussoy.api.config;

public final class Config {
    public static final String BASE_URL = System.getProperty("baseUrl",
            System.getenv().getOrDefault("BASE_URL", "https://fakerestapi.azurewebsites.net"));
    private Config(){}
}
