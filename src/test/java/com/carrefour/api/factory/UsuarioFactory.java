package com.carrefour.api.factory;

import com.carrefour.api.model.Usuario;
import net.datafaker.Faker;

import java.util.Locale;
import java.util.UUID;

/**
 * Gera massa de dados dinâmica para os testes.
 *
 * O e-mail é sempre único (prefixo + UUID) para evitar colisão de "email já em uso"
 * quando os testes rodam em paralelo ou várias vezes no mesmo dia, já que o
 * ambiente online do ServeRest é compartilhado.
 */
public final class UsuarioFactory {

    private static final Faker FAKER = new Faker(new Locale("pt", "BR"));

    private UsuarioFactory() {
    }

    /** Usuário administrador válido e pronto para cadastro. */
    public static Usuario usuarioAdministrador() {
        return novoUsuario("true");
    }

    /** Usuário comum (não administrador) válido e pronto para cadastro. */
    public static Usuario usuarioComum() {
        return novoUsuario("false");
    }

    private static Usuario novoUsuario(String administrador) {
        return Usuario.builder()
                .nome(FAKER.name().fullName())
                .email(emailUnico())
                .password(FAKER.internet().password(8, 12))
                .administrador(administrador);
    }

    /** Gera um e-mail garantidamente único. */
    public static String emailUnico() {
        String uid = UUID.randomUUID().toString().substring(0, 8);
        return "qa_" + uid + "@carrefour-teste.com";
    }

    /** ID inexistente (16 caracteres, mesmo formato do ServeRest) para cenários 4xx. */
    public static String idInexistente() {
        return "0000000000000000";
    }
}

