package com.fiapx.core.user.domain.model;

import com.fiapx.core.shared.exception.DomainException;
import com.fiapx.core.shared.model.AuditableModel;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.util.Locale;
import java.util.UUID;

import static java.util.Objects.isNull;

@Entity
@Table(name = "users")
public class User extends AuditableModel {

    @Id
    private UUID id;

    private String name;

    private String email;

    private String password;

    protected User() {
    }

    private User(UUID id, String name, String email, String password) {
        this.id = id;
        this.name = name;
        this.email = email;
        this.password = password;
    }

    public static User create(String name, String email, String password) {
        return new User(
                UUID.randomUUID(),
                required(name, "Nome é obrigatório").trim(),
                normalizeEmail(required(email, "E-mail é obrigatório")),
                required(password, "Senha é obrigatória"));
    }

    public static String normalizeEmail(String email) {
        return email.trim().toLowerCase(Locale.ROOT);
    }

    private static String required(String value, String message) {
        if (isNull(value) || value.isBlank()) {
            throw new DomainException(message);
        }
        return value;
    }

    public UUID getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getEmail() {
        return email;
    }

    public String getPassword() {
        return password;
    }
}
