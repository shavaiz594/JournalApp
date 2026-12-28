package org.example.entity;

import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.Instant;
@Data
@NoArgsConstructor
@Document(collection = "revokedToken")
public class RevokedToken {
    @Id
    private String id; // SHA-256 hash of JWT

    @Indexed(expireAfter = "0s")
    private Instant expiresAt;
    public RevokedToken(String id, Instant expiresAt) {
        this.id = id;
        this.expiresAt = expiresAt;
    }
}
