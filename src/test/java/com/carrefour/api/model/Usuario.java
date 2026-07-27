package com.carrefour.api.model;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * Representa o recurso "usuário" da API ServeRest.
 * O campo administrador é uma String ("true"/"false"), conforme exigido pela API.
 * {@link JsonInclude} evita enviar campos nulos no corpo das requisições,
 * o que permite reutilizar este POJO em cenários de campos obrigatórios ausentes.
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
public class Usuario {

    private String nome;
    private String email;
    private String password;
    private String administrador;

    @JsonProperty("_id")
    private String id;

    public Usuario() {
    }

    public Usuario(String nome, String email, String password, String administrador) {
        this.nome = nome;
        this.email = email;
        this.password = password;
        this.administrador = administrador;
    }

    // ---- Builder fluente (facilita a legibilidade dos testes) ----

    public static Usuario builder() {
        return new Usuario();
    }

    public Usuario nome(String nome) {
        this.nome = nome;
        return this;
    }

    public Usuario email(String email) {
        this.email = email;
        return this;
    }

    public Usuario password(String password) {
        this.password = password;
        return this;
    }

    public Usuario administrador(String administrador) {
        this.administrador = administrador;
        return this;
    }

    // ---- Getters / Setters ----

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getAdministrador() {
        return administrador;
    }

    public void setAdministrador(String administrador) {
        this.administrador = administrador;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }
}

