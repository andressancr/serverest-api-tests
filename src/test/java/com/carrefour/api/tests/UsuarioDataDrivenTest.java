package com.carrefour.api.tests;

import com.carrefour.api.base.BaseTest;
import com.carrefour.api.client.UsuarioClient;
import com.carrefour.api.factory.UsuarioFactory;
import com.carrefour.api.model.Usuario;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.Severity;
import io.qameta.allure.SeverityLevel;
import io.qameta.allure.Story;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

import java.io.InputStream;
import java.util.Arrays;
import java.util.stream.Stream;

import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.hasLength;

/**
 * Demonstra a técnica de data-driven testing: os dados de teste ficam separados
 * da lógica, em um arquivo JSON externo (src/test/resources/data/usuarios.data.json).
 *
 * O teste percorre cada item do arquivo e gera um caso de teste. Para adicionar
 * um novo cenário de cadastro, basta acrescentar um objeto ao JSON — nenhum
 * código precisa ser alterado.
 *
 * O e-mail é gerado dinamicamente em runtime (não fica no arquivo) para garantir
 * unicidade no ambiente online compartilhado do ServeRest.
 */
@Epic("Usuários")
@Feature("POST /usuarios - Data-Driven")
class UsuarioDataDrivenTest extends BaseTest {

    private static UsuarioClient usuarioClient;

    @BeforeAll
    static void setup() {
        usuarioClient = new UsuarioClient(requestSpec);
    }

    @ParameterizedTest(name = "Deve cadastrar {0}")
    @MethodSource("cenariosDeCadastro")
    @Story("Cadastro com massa externa")
    @Severity(SeverityLevel.CRITICAL)
    void deveCadastrarUsuariosComDadosExternos(CenarioCadastro cenario) {
        Usuario usuario = Usuario.builder()
                .nome(cenario.nome)
                .email(UsuarioFactory.emailUnico())
                .password("Senha@123")
                .administrador(cenario.administrador);

        usuarioClient.cadastrar(usuario)
                .then()
                .statusCode(201)
                .body("message", equalTo("Cadastro realizado com sucesso"))
                .body("_id", hasLength(16));
    }

    /** Lê os cenários do arquivo JSON externo. */
    static Stream<CenarioCadastro> cenariosDeCadastro() throws Exception {
        ObjectMapper mapper = new ObjectMapper();
        try (InputStream is = UsuarioDataDrivenTest.class
                .getResourceAsStream("/data/usuarios.data.json")) {
            return Arrays.stream(mapper.readValue(is, CenarioCadastro[].class));
        }
    }

    /** POJO que representa um item do arquivo de dados. */
    @JsonIgnoreProperties(ignoreUnknown = true)
    static class CenarioCadastro {
        public String cenario;
        public String nome;
        public String administrador;

        @Override
        public String toString() {
            return cenario;
        }
    }
}

