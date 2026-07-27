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
import org.junit.jupiter.api.Test;

import java.util.Map;

import static io.restassured.module.jsv.JsonSchemaValidator.matchesJsonSchemaInClasspath;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.startsWith;

@Epic("Autenticação")
@Feature("POST /login")
class LoginTest extends BaseTest {

    private static LoginClient loginClient;
    private static Usuario usuarioValido;

    @BeforeAll
    static void setup() {
        loginClient = new LoginClient(requestSpec);
        UsuarioClient usuarioClient = new UsuarioClient(requestSpec);

        // Cria um usuário próprio para não depender de massa pré-existente
        // (o ambiente online do ServeRest limpa os dados diariamente).
        usuarioValido = UsuarioFactory.usuarioAdministrador();
        usuarioClient.cadastrarERetornarId(usuarioValido);
    }

    @Test
    @Story("Login com sucesso")
    @Severity(SeverityLevel.BLOCKER)
    @DisplayName("Deve autenticar com credenciais válidas e retornar token JWT")
    void deveAutenticarComCredenciaisValidas() {
        loginClient.login(usuarioValido.getEmail(), usuarioValido.getPassword())
                .then()
                .statusCode(200)
                .body("message", equalTo("Login realizado com sucesso"))
                .body("authorization", startsWith("Bearer "))
                .body(matchesJsonSchemaInClasspath("schemas/login-response-schema.json"));
    }

    @Test
    @Story("Login inválido")
    @Severity(SeverityLevel.CRITICAL)
    @DisplayName("Deve rejeitar login com senha incorreta")
    void deveRejeitarSenhaIncorreta() {
        loginClient.login(usuarioValido.getEmail(), "senha-errada")
                .then()
                .statusCode(401)
                .body("message", equalTo("Email e/ou senha inválidos"));
    }

    @Test
    @Story("Login inválido")
    @Severity(SeverityLevel.CRITICAL)
    @DisplayName("Deve rejeitar login com e-mail não cadastrado")
    void deveRejeitarEmailNaoCadastrado() {
        loginClient.login(UsuarioFactory.emailUnico(), "qualquer123")
                .then()
                .statusCode(401)
                .body("message", equalTo("Email e/ou senha inválidos"));
    }

    @Test
    @Story("Validação de campos obrigatórios")
    @Severity(SeverityLevel.NORMAL)
    @DisplayName("Deve retornar 400 ao enviar login sem campos obrigatórios")
    void deveRetornar400SemCamposObrigatorios() {
        loginClient.login(Map.of())
                .then()
                .statusCode(400)
                .body("email", equalTo("email não pode ficar em branco"))
                .body("password", equalTo("password não pode ficar em branco"));
    }
}


