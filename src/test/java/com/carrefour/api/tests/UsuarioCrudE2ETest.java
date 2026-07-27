package com.carrefour.api.tests;

import com.carrefour.api.base.BaseTest;
import com.carrefour.api.client.LoginClient;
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
import org.junit.jupiter.api.MethodOrderer;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestMethodOrder;

import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.startsWith;

/**
 * Fluxo end-to-end que exercita todo o ciclo de vida de um usuário na ordem real
 * de uso: autentica, cadastra, consulta, atualiza e por fim exclui, validando
 * cada transição de estado.
 */
@Epic("Usuários")
@Feature("Fluxo E2E - CRUD completo")
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class UsuarioCrudE2ETest extends BaseTest {

    private static UsuarioClient usuarioClient;
    private static LoginClient loginClient;

    private static Usuario usuario;
    private static String id;

    @BeforeAll
    static void setup() {
        usuarioClient = new UsuarioClient(requestSpec);
        loginClient = new LoginClient(requestSpec);
        usuario = UsuarioFactory.usuarioAdministrador();
    }

    @Test
    @Order(1)
    @Story("Create")
    @Severity(SeverityLevel.BLOCKER)
    @DisplayName("1. Cadastra o usuário (POST)")
    void cadastra() {
        id = usuarioClient.cadastrar(usuario)
                .then()
                .statusCode(201)
                .body("message", equalTo("Cadastro realizado com sucesso"))
                .extract()
                .path("_id");
    }

    @Test
    @Order(2)
    @Story("Auth")
    @Severity(SeverityLevel.CRITICAL)
    @DisplayName("2. Autentica com o usuário recém-criado (POST /login)")
    void autentica() {
        loginClient.login(usuario.getEmail(), usuario.getPassword())
                .then()
                .statusCode(200)
                .body("authorization", startsWith("Bearer "));
    }

    @Test
    @Order(3)
    @Story("Read")
    @Severity(SeverityLevel.CRITICAL)
    @DisplayName("3. Consulta o usuário pelo id (GET /usuarios/{id})")
    void consulta() {
        usuarioClient.buscarPorId(id)
                .then()
                .statusCode(200)
                .body("email", equalTo(usuario.getEmail()));
    }

    @Test
    @Order(4)
    @Story("Update")
    @Severity(SeverityLevel.CRITICAL)
    @DisplayName("4. Atualiza o usuário (PUT /usuarios/{id})")
    void atualiza() {
        usuario.setNome("Nome Atualizado E2E");

        usuarioClient.atualizar(id, usuario)
                .then()
                .statusCode(200)
                .body("message", equalTo("Registro alterado com sucesso"));

        usuarioClient.buscarPorId(id)
                .then()
                .statusCode(200)
                .body("nome", equalTo("Nome Atualizado E2E"));
    }

    @Test
    @Order(5)
    @Story("Delete")
    @Severity(SeverityLevel.CRITICAL)
    @DisplayName("5. Exclui o usuário e confirma a remoção (DELETE /usuarios/{id})")
    void exclui() {
        usuarioClient.excluir(id)
                .then()
                .statusCode(200)
                .body("message", equalTo("Registro excluído com sucesso"));

        usuarioClient.buscarPorId(id)
                .then()
                .statusCode(400)
                .body("message", equalTo("Usuário não encontrado"));
    }
}

