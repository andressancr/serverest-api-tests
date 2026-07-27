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
import static org.hamcrest.Matchers.hasLength;

@Epic("Usuários")
@Feature("PUT /usuarios/{id}")
class UsuarioPutTest extends BaseTest {

    private static UsuarioClient usuarioClient;

    @BeforeAll
    static void setup() {
        usuarioClient = new UsuarioClient(requestSpec);
    }

    @Test
    @Story("Atualização com sucesso")
    @Severity(SeverityLevel.CRITICAL)
    @DisplayName("Deve atualizar os dados de um usuário existente")
    void deveAtualizarUsuarioExistente() {
        Usuario original = UsuarioFactory.usuarioComum();
        String id = usuarioClient.cadastrarERetornarId(original);

        Usuario alterado = UsuarioFactory.usuarioAdministrador();
        alterado.setEmail(original.getEmail()); // mantém o e-mail para não colidir

        usuarioClient.atualizar(id, alterado)
                .then()
                .statusCode(200)
                .body("message", equalTo("Registro alterado com sucesso"));

        // Confirma que a alteração foi persistida
        usuarioClient.buscarPorId(id)
                .then()
                .statusCode(200)
                .body("nome", equalTo(alterado.getNome()))
                .body("administrador", equalTo("true"));
    }

    @Test
    @Story("Upsert")
    @Severity(SeverityLevel.NORMAL)
    @DisplayName("Deve criar um novo usuário quando o id informado não existir (upsert)")
    void deveCriarUsuarioQuandoIdNaoExistir() {
        Usuario novo = UsuarioFactory.usuarioComum();

        usuarioClient.atualizar(UsuarioFactory.idInexistente(), novo)
                .then()
                .statusCode(201)
                .body("message", equalTo("Cadastro realizado com sucesso"))
                .body("_id", hasLength(16));
    }

    @Test
    @Story("E-mail duplicado")
    @Severity(SeverityLevel.NORMAL)
    @DisplayName("Deve impedir atualização que use e-mail já cadastrado por outro usuário")
    void deveImpedirAtualizacaoComEmailDuplicado() {
        // Usuário A e usuário B
        Usuario usuarioA = UsuarioFactory.usuarioComum();
        usuarioClient.cadastrarERetornarId(usuarioA);

        Usuario usuarioB = UsuarioFactory.usuarioComum();
        String idB = usuarioClient.cadastrarERetornarId(usuarioB);

        // Tenta atualizar B usando o e-mail de A
        usuarioB.setEmail(usuarioA.getEmail());

        usuarioClient.atualizar(idB, usuarioB)
                .then()
                .statusCode(400)
                .body("message", equalTo("Este email já está sendo usado"));
    }
}

