package com.carrefour.api.base;

import io.qameta.allure.restassured.AllureRestAssured;
import io.restassured.RestAssured;
import io.restassured.builder.RequestSpecBuilder;
import io.restassured.builder.ResponseSpecBuilder;
import io.restassured.filter.log.RequestLoggingFilter;
import io.restassured.filter.log.ResponseLoggingFilter;
import io.restassured.http.ContentType;
import io.restassured.specification.RequestSpecification;
import io.restassured.specification.ResponseSpecification;
import org.junit.jupiter.api.BeforeAll;

/**
 * Configuração base compartilhada por todas as classes de teste.
 *
 * - Define a base URI (sobrescrevível via variável de ambiente ou -D para rodar
 *   contra um ServeRest local: {@code -DbaseUri=http://localhost:3000}).
 * - Registra o {@link AllureRestAssured} para que cada request/response apareça
 *   no relatório Allure.
 * - Registra filtros de log para facilitar o debug no console/CI.
 */
public abstract class BaseTest {

    protected static final String BASE_URI = resolveBaseUri();

    protected static RequestSpecification requestSpec;
    protected static ResponseSpecification responseSpecJson;

    @BeforeAll
    static void globalSetup() {
        RestAssured.baseURI = BASE_URI;

        requestSpec = new RequestSpecBuilder()
                .setBaseUri(BASE_URI)
                .setContentType(ContentType.JSON)
                .setAccept(ContentType.JSON)
                .addFilter(new AllureRestAssured())
                .addFilter(new RequestLoggingFilter())
                .addFilter(new ResponseLoggingFilter())
                .build();

        responseSpecJson = new ResponseSpecBuilder()
                .expectContentType(ContentType.JSON)
                .build();

        // Não falha se o corpo esperado não for validado no primeiro erro.
        RestAssured.enableLoggingOfRequestAndResponseIfValidationFails();
    }

    private static String resolveBaseUri() {
        String fromProperty = System.getProperty("baseUri");
        if (fromProperty != null && !fromProperty.isBlank()) {
            return fromProperty;
        }
        String fromEnv = System.getenv("BASE_URI");
        if (fromEnv != null && !fromEnv.isBlank()) {
            return fromEnv;
        }
        return "https://serverest.dev";
    }
}

