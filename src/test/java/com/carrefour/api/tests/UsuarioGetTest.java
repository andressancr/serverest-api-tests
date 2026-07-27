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

import static io.restassured.module.jsv.JsonSchemaValidator.matchesJsonSchemaInClasspath;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.greaterThanOrEqualTo;

@Epic("Usuários")
@Feature("GET /usuarios")
class UsuarioGetTest extends BaseTest {

    private static UsuarioClient usuarioClient;
    private static Usuario usuarioCadastrado;
    private static String idCadastrado;

    @BeforeAll
    static void setup() {
        usuarioClient = new UsuarioClient(requestSpec);
        usuarioCadastrado = UsuarioFactory.usuarioAdministrador();
        idCadastrado = usuarioClient.cadastrarERetornarId(usuarioCadastrado);
    }

    @Test
    @Story("Listagem")
    @Severity(SeverityLevel.CRITICAL)
    @DisplayName("Deve listar todos os usuários com quantidade e array de usuários")
    void deveListarTodosOsUsuarios() {
        usuarioClient.listar()
                .then()
                .statusCode(200)
                .body("quantidade", greaterThanOrEqualTo(1))
                .body("usuarios", org.hamcrest.Matchers.notNullValue())
                .body(matchesJsonSchemaInClasspath("schemas/usuarios-lista-schema.json"));
    }

    @Test
    @Story("Filtro")
    @Severity(SeverityLevel.NORMAL)
    @DisplayName("Deve filtrar a listagem por e-mail e retornar apenas o usuário correspondente")
    void deveFiltrarPorEmail() {
        usuarioClient.listarComFiltro("email", usuarioCadastrado.getEmail())
                .then()
                .statusCode(200)
                .body("quantidade", equalTo(1))
                .body("usuarios[0].email", equalTo(usuarioCadastrado.getEmail()))
                .body("usuarios[0]._id", equalTo(idCadastrado));
    }

    @Test
    @Story("Filtro")
    @Severity(SeverityLevel.MINOR)
    @DisplayName("Deve retornar quantidade zero ao filtrar por e-mail inexistente")
    void deveRetornarVazioParaEmailInexistente() {
        usuarioClient.listarComFiltro("email", UsuarioFactory.emailUnico())
                .then()
                .statusCode(200)
                .body("quantidade", equalTo(0))
                .body("usuarios", equalTo(java.util.List.of()));
    }
}

