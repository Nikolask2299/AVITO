package com.avito.qa.config;

import io.restassured.builder.RequestSpecBuilder;
import io.restassured.filter.log.LogDetail;
import io.restassured.specification.RequestSpecification;

public class ApiConfig {
    public static RequestSpecification spec_v1() {
        return new RequestSpecBuilder()
            .setBaseUri("https://qa-internship.avito.com")
            .setBasePath("/api/1")
            .addHeader("Accept", "application/json")
            .addHeader("Content-Type", "application/json")
            .log(LogDetail.ALL)
            .build();
    }

    public static RequestSpecification spec_v2() {
        return new RequestSpecBuilder()
            .setBaseUri("https://qa-internship.avito.com")
            .setBasePath("/api/2")
            .addHeader("Accept", "application/json")
            .addHeader("Content-Type", "application/json")
            .log(LogDetail.ALL)
            .build();
    }
}
