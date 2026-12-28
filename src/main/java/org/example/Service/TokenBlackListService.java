package org.example.Service;

import lombok.RequiredArgsConstructor;

import org.example.Utils.JwtUtil;
import org.example.entity.RevokedToken;
import org.example.repository.RevokedTokenRepository;
import org.springframework.stereotype.Service;


import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.Instant;
import java.util.HexFormat;

@Service
@RequiredArgsConstructor
public class TokenBlackListService {

    private final RevokedTokenRepository repository;
    private final JwtUtil jwtUtil;

    public void revokeToken(String token) {

        String hash = hashToken(token);

        Instant expiry = jwtUtil
                .extractExpiration(token)
                .toInstant();

        if (expiry.isAfter(Instant.now())) {

            RevokedToken revokedToken =
                    new RevokedToken(hash, expiry);

            repository.save(revokedToken);
        }
    }

    public boolean isRevoked(String token) {

        String hash = hashToken(token);

        return repository.existsById(hash);
    }
    private String hashToken(String token) {

        try {

            MessageDigest digest =
                    java.security.MessageDigest.getInstance("SHA-256");

            byte[] hash = digest.digest(
                    token.getBytes(StandardCharsets.UTF_8)
            );

            return HexFormat.of().formatHex(hash);

        } catch (NoSuchAlgorithmException e) {

            throw new IllegalStateException(
                    "SHA-256 algorithm unavailable", e
            );
        }
    }


}
