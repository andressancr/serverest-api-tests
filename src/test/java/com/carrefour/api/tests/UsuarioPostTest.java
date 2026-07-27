package com.carrefour.api.tests;

import com.carrefour.api.base.BaseTest;
import com.carrefour.api.client.UsuarioClient;
import com.carrefour.api.factory.UsuarioFactory;
import com.carrefour.api.model.Usuario;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.Severity;
import io.qameta.allure.SeverityLevel;
import io.qameta.allure.Story;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.Map;

import static io.restassured.module.jsv.JsonSchemaValidator.matchesJsonSchemaInClasspath;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.hasLength;
import static org.hamcrest.Matchers.notNullValue;

@Epic("Usuários")
@Feature("POST /usuarios")
class UsuarioPostTest extends BaseTest {

    private static UsuarioClient usuarioClient;

    @BeforeAll
    static void setup() {
        usuarioClient = new UsuarioClient(requestSpec);
    }

    @Test
    @Story("Cadastro com sucesso")
    @Severity(SeverityLevel.BLOCKER)
    @DisplayName("Deve cadastrar usuário administrador com sucesso")
    void deveCadastrarUsuarioAdministrador() {
        Usuario usuario = UsuarioFactory.usuarioAdministrador();

        usuarioClient.cadastrar(usuario)
                .then()
                .statusCode(201)
                .body("message", equalTo("Cadastro realizado com sucesso"))
                .body("_id", notNullValue())
                .body("_id", hasLength(16))
                .body(matchesJsonSchemaInClasspath("schemas/cadastro-response-schema.json"));
    }

    @Test
    @Story("Cadastro com sucesso")
    @Severity(SeverityLevel.NORMAL)
    @DisplayName("Deve cadastrar usuário comum (não administrador) com sucesso")
    void deveCadastrarUsuarioComum() {
        Usuario usuario = UsuarioFactory.usuarioComum();

        usuarioClient.cadastrar(usuario)
                .then()
                .statusCode(201)
                .body("message", equalTo("Cadastro realizado com sucesso"));
    }

    @Test
    @Story("E-mail duplicado")
    @Severity(SeverityLevel.CRITICAL)
    @DisplayName("Deve impedir cadastro com e-mail já utilizado")
    void deveImpedirCadastroComEmailDuplicado() {
        Usuario usuario = UsuarioFactory.usuarioAdministrador();
        usuarioClient.cadastrar(usuario).then().statusCode(201); // primeiro cadastro

        usuarioClient.cadastrar(usuario) // segundo com mesmo e-mail
                .then()
                .statusCode(400)
                .body("message", equalTo("Este email já está sendo usado"));
    }

    @Test
    @Story("Validação de campos obrigatórios")
    @Severity(SeverityLevel.NORMAL)
    @DisplayName("Deve retornar 400 ao cadastrar sem campos obrigatórios")
    void deveRetornar400SemCamposObrigatorios() {
        usuarioClient.cadastrar(Map.of())
                .then()
                .statusCode(400)
                .body("nome", equalTo("nome é obrigatório"))
                .body("email", equalTo("email é obrigatório"))
                .body("password", equalTo("password é obrigatório"))
                .body("administrador", equalTo("administrador é obrigatório"));
    }

    @Test
    @Story("Validação de formato")
    @Severity(SeverityLevel.NORMAL)
    @DisplayName("Deve retornar 400 ao cadastrar com e-mail em formato inválido")
    void deveRetornar400ComEmailInvalido() {
        Usuario usuario = UsuarioFactory.usuarioAdministrador();
        usuario.setEmail("email-sem-arroba");

        usuarioClient.cadastrar(usuario)
                .then()
                .statusCode(400)
                .body("email", equalTo("email deve ser um email válido"));
    }

    @Test
    @Story("Validação de formato")
    @Severity(SeverityLevel.NORMAL)
    @DisplayName("Deve retornar 400 quando administrador não for 'true' ou 'false'")
    void deveRetornar400ComAdministradorInvalido() {
        Usuario usuario = UsuarioFactory.usuarioAdministrador();
        usuario.setAdministrador("talvez");

        usuarioClient.cadastrar(usuario)
                .then()
                .statusCode(400)
                .body("administrador", equalTo("administrador deve ser 'true' ou 'false'"));
    }
}

