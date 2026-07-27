package com.carrefour.api.client;

import com.carrefour.api.model.Usuario;
import io.qameta.allure.Step;
import io.restassured.response.Response;
import io.restassured.specification.RequestSpecification;

import static io.restassured.RestAssured.given;

/**
 * Encapsula as chamadas aos 5 endpoints CRUD de /usuarios do ServeRest:
 *  - GET    /usuarios
 *  - POST   /usuarios
 *  - GET    /usuarios/{id}
 *  - PUT    /usuarios/{id}
 *  - DELETE /usuarios/{id}
 */
public class UsuarioClient {

    private static final String USUARIOS = "/usuarios";
    private static final String USUARIO_POR_ID = "/usuarios/{id}";

    private final RequestSpecification spec;

    public UsuarioClient(RequestSpecification spec) {
        this.spec = spec;
    }

    @Step("GET /usuarios - listar todos os usuários")
    public Response listar() {
        return given().spec(spec).when().get(USUARIOS);
    }

    @Step("GET /usuarios - filtrar por query params")
    public Response listarComFiltro(String param, String valor) {
        return given().spec(spec).queryParam(param, valor).when().get(USUARIOS);
    }

    @Step("POST /usuarios - cadastrar usuário")
    public Response cadastrar(Object body) {
        return given().spec(spec).body(body).when().post(USUARIOS);
    }

    @Step("GET /usuarios/{id} - buscar usuário por id")
    public Response buscarPorId(String id) {
        return given().spec(spec).pathParam("id", id).when().get(USUARIO_POR_ID);
    }

    @Step("PUT /usuarios/{id} - atualizar usuário")
    public Response atualizar(String id, Object body) {
        return given().spec(spec).pathParam("id", id).body(body).when().put(USUARIO_POR_ID);
    }

    @Step("DELETE /usuarios/{id} - excluir usuário")
    public Response excluir(String id) {
        return given().spec(spec).pathParam("id", id).when().delete(USUARIO_POR_ID);
    }

    /** Helper: cadastra um usuário válido e devolve o _id gerado. */
    @Step("Pré-condição: cadastrar usuário e extrair _id")
    public String cadastrarERetornarId(Usuario usuario) {
        return cadastrar(usuario)
                .then()
                .statusCode(201)
                .extract()
                .path("_id");
    }
}

