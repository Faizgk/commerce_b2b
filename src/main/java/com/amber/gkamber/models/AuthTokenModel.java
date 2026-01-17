package com.amber.gkamber.models;

import com.amber.gkamber.enums.TokenType;
import com.fasterxml.jackson.annotation.JsonBackReference;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;


@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "tokens")
public class AuthTokenModel {

    @Id
    @Column(name = "token")
    private String token;

    @ToString.Exclude
    @ManyToOne
    @JoinColumn(name = "t_user_id")
    @JsonBackReference
    private UserModel user;

    @Column(name = "t_issued_at")
    private Long issuedAt;

    @Column(name = "t_expires_at")
    private Long expiresAt;

    // A field to indicate if it's an ACCESS or REFRESH token
    @Enumerated(EnumType.STRING)
    @Column(name = "t_type")
    private TokenType tokenType;

    @Column(name = "t_device_fcm_token")
    private String deviceFcmToken;

    @Column(name = "t_is_revoked")
    private boolean revoked;


}
