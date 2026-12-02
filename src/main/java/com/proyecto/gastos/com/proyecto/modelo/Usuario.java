package com.proyecto.gastos.com.proyecto.modelo;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "usuarios")
public class Usuario {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(name = "nombre_usuario", nullable = false, length = 30)
    private String nombreUsuario;

    @Column(name = "password_hash", nullable = false, length = 100)
    private String passwordHash;

    @Column(name = "language_code", nullable = false, length = 2)
    private String languageCode = "es";

    @Column(name = "country_code", nullable = false, length = 2)
    private String countryCode = "CO";

    @Column(name = "email", length = 254)
    private String email;

    @Column(name = "email_verificado", nullable = false)
    private boolean emailVerificado;

    protected Usuario() {
    }

    public Usuario(String nombreUsuario, String passwordHash) {
        this(nombreUsuario, passwordHash, "es", "CO");
    }

    public Usuario(String nombreUsuario, String passwordHash, String languageCode,
            String countryCode) {
        this.nombreUsuario = nombreUsuario;
        this.passwordHash = passwordHash;
        this.languageCode = languageCode;
        this.countryCode = countryCode;
    }

    public Integer getId() {
        return id;
    }

    public String getNombreUsuario() {
        return nombreUsuario;
    }

    public String getPasswordHash() {
        return passwordHash;
    }

    public String getLanguageCode() {
        return languageCode;
    }

    public void setLanguageCode(String languageCode) {
        this.languageCode = languageCode;
    }

    public String getCountryCode() {
        return countryCode;
    }

    public void setCountryCode(String countryCode) {
        this.countryCode = countryCode;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public boolean isEmailVerificado() {
        return emailVerificado;
    }

    public void setEmailVerificado(boolean emailVerificado) {
        this.emailVerificado = emailVerificado;
    }
}
