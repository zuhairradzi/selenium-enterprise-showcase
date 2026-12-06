package com.showcase.api;

import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.showcase.config.Config;
import io.restassured.builder.RequestSpecBuilder;
import io.restassured.common.mapper.factory.Jackson2ObjectMapperFactory;
import io.restassured.config.HttpClientConfig;
import io.restassured.config.ObjectMapperConfig;
import io.restassured.config.RestAssuredConfig;
import io.restassured.http.ContentType;
import io.restassured.specification.RequestSpecification;

/**
 * WHY THIS EXISTS: every request to a system shares the same base URI, content
 * type, timeouts, JSON mapping and reporting. A kickstart test repeats
 * given().baseUri("https://...").contentType("application/json") everywhere;
 * here it is defined ONCE per system and every client starts from it.
 */
public final class ApiSpecs {

    /** One mapper for the whole suite: ISO dates ("2027-01-31"), tolerant of new fields. */
    public static final ObjectMapper JSON = new ObjectMapper()
            .registerModule(new JavaTimeModule())
            .disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS)
            // Models stay green if the API ADDS a field; the schema contract test catches it instead.
            .disable(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES);

    private ApiSpecs() {}

    public static RequestSpecification restfulBooker() {
        return forBaseUri(Config.apiBaseUrl());
    }

    /** Same habits, second system: only the base URI differs. */
    public static RequestSpecification platform() {
        return forBaseUri(Config.platformApiBaseUrl());
    }

    private static RequestSpecification forBaseUri(String baseUri) {
        RequestSpecBuilder builder = new RequestSpecBuilder()
                .setBaseUri(baseUri)
                .setContentType(ContentType.JSON)
                // Exactly "application/json": ContentType.JSON expands to four types,
                // and restful-booker answers 418 I'm a teapot to anything but this one.
                .setAccept("application/json")
                .setConfig(restAssuredConfig());
        if (Config.logApiAsCurl()) {
            builder.addFilter(new ApiCallReporter());
        }
        return builder.build();
    }

    private static RestAssuredConfig restAssuredConfig() {
        Jackson2ObjectMapperFactory sharedMapper = (type, charset) -> JSON;
        return RestAssuredConfig.config()
                .httpClient(HttpClientConfig.httpClientConfig()
                        .connectTimeout(Config.apiTimeout())
                        .readTimeout(Config.apiTimeout()))
                .objectMapperConfig(ObjectMapperConfig.objectMapperConfig().jackson2ObjectMapperFactory(sharedMapper));
    }
}
