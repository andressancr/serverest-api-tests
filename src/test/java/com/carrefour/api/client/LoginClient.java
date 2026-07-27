package com.carrefour.api.client;

import io.qameta.allure.Step;
import io.restassured.response.Response;
import io.restassured.specification.RequestSpecification;

import java.util.Map;

import static io.restassured.RestAssured.given;

/**
 * Encapsula as chamadas ao endpoint de autenticação POST /login do ServeRest.
 */
public class LoginClient {

    private final RequestSpecification spec;

    public LoginClient(RequestSpecification spec) {
        this.spec = spec;
    }

    @Step("POST /login - autenticar com email={email}")
    public Response login(String email, String password) {
        return given()
                .spec(spec)
                .body(Map.of("email", email, "password", password))
                .when()
                .post("/login");
    }

    @Step("POST /login - autenticar com corpo cru")
    public Response login(Object body) {
        return given()
                .spec(spec)
                .body(body)
                .when()
                .post("/login");
    }

    /** Faz login e retorna apenas o token (campo authorization: "Bearer xxx"). */
    @Step("Obter token de autenticação para email={email}")
    public String obterToken(String email, String password) {
        return login(email, password)
                .then()
                .statusCode(200)
                .extract()
                .path("authorization");
    }
}

