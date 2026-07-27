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

import static org.hamcrest.Matchers.equalTo;

@Epic("Usuários")
@Feature("GET /usuarios/{id}")
class UsuarioGetByIdTest extends BaseTest {

    private static UsuarioClient usuarioClient;
    private static Usuario usuario;
    private static String id;

    @BeforeAll
    static void setup() {
        usuarioClient = new UsuarioClient(requestSpec);
        usuario = UsuarioFactory.usuarioAdministrador();
        id = usuarioClient.cadastrarERetornarId(usuario);
    }

    @Test
    @Story("Busca com sucesso")
    @Severity(SeverityLevel.CRITICAL)
    @DisplayName("Deve retornar os detalhes de um usuário existente pelo id")
    void deveBuscarUsuarioExistentePorId() {
        usuarioClient.buscarPorId(id)
                .then()
                .statusCode(200)
                .body("_id", equalTo(id))
                .body("nome", equalTo(usuario.getNome()))
                .body("email", equalTo(usuario.getEmail()))
                .body("administrador", equalTo(usuario.getAdministrador()));
    }

    @Test
    @Story("Usuário inexistente")
    @Severity(SeverityLevel.NORMAL)
    @DisplayName("Deve retornar 400 ao buscar por id inexistente")
    void deveRetornar400ParaIdInexistente() {
        usuarioClient.buscarPorId(UsuarioFactory.idInexistente())
                .then()
                .statusCode(400)
                .body("message", equalTo("Usuário não encontrado"));
    }
}

