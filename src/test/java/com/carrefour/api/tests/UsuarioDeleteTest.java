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
@Feature("DELETE /usuarios/{id}")
class UsuarioDeleteTest extends BaseTest {

    private static UsuarioClient usuarioClient;

    @BeforeAll
    static void setup() {
        usuarioClient = new UsuarioClient(requestSpec);
    }

    @Test
    @Story("Exclusão com sucesso")
    @Severity(SeverityLevel.CRITICAL)
    @DisplayName("Deve excluir um usuário existente")
    void deveExcluirUsuarioExistente() {
        Usuario usuario = UsuarioFactory.usuarioComum();
        String id = usuarioClient.cadastrarERetornarId(usuario);

        usuarioClient.excluir(id)
                .then()
                .statusCode(200)
                .body("message", equalTo("Registro excluído com sucesso"));

        // Confirma que o usuário não existe mais
        usuarioClient.buscarPorId(id)
                .then()
                .statusCode(400)
                .body("message", equalTo("Usuário não encontrado"));
    }

    @Test
    @Story("Exclusão de inexistente")
    @Severity(SeverityLevel.MINOR)
    @DisplayName("Deve retornar 200 e mensagem de nenhum registro ao excluir id inexistente")
    void deveRetornarNenhumRegistroParaIdInexistente() {
        usuarioClient.excluir(UsuarioFactory.idInexistente())
                .then()
                .statusCode(200)
                .body("message", equalTo("Nenhum registro excluído"));
    }
}

