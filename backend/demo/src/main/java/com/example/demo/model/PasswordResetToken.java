
package com.example.demo.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "password_reset_token")
public class PasswordResetToken {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(nullable = false, unique = true)
    private String token;

    @OneToOne
    @JoinColumn(name = "client_id", referencedColumnName = "id", unique = true)
    private client client;

    private LocalDateTime expiryDate;

    public PasswordResetToken() {
    }

    public PasswordResetToken(String token, client client, LocalDateTime expiryDate) {
        this.token = token;
        this.client = client;
        this.expiryDate = expiryDate;
    }

    // Getters and setters

    public Integer getId() {
        return id;
    }

    public String getToken() {
        return token;
    }

    public client getClient() {
        return client;
    }

    public LocalDateTime getExpiryDate() {
        return expiryDate;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public void setToken(String token) {
        this.token = token;
    }

    public void setClient(client client) {
        this.client = client;
    }

    public void setExpiryDate(LocalDateTime expiryDate) {
        this.expiryDate = expiryDate;
    }
}
// (Assuming the class looks like this)
