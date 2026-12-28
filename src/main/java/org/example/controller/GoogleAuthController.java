package org.example.controller;

import com.google.api.client.googleapis.auth.oauth2.GoogleIdToken;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.example.Dto.GoogleLoginRequest;
import org.example.Service.GoogleTokenService;
import org.example.Utils.JwtUtil;
import org.example.entity.UserEntry;
import org.example.repository.Userrepo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.*;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.*;

@Slf4j
@Tag(name = "Google OAuth", description = "Google OAuth authentication integration"
)
@SecurityRequirement(name = "Bearer Authentication")
@RestController
@RequestMapping("/auth")
public class GoogleAuthController {

    @Autowired
    private GoogleTokenService googleTokenService;

    @Autowired
    private Userrepo userrepo;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private JwtUtil jwtUtil;
    @Operation(
            summary = "Login using Google",
            description = "Authenticates the user using Google OAuth credentials. " +
                    "Creates a new user if one does not already exist and returns a JWT token.",
            tags = {"Google OAuth"}
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Google authentication successful. JWT token returned."
            ),
            @ApiResponse(
                    responseCode = "401",
                    description = "Google authentication failed or email is not verified."
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Invalid request body or missing Google credential."
            )
    })
    @PostMapping("/google")
    public ResponseEntity<?> googleLogin(
            @RequestBody GoogleLoginRequest request) {
        try {
            GoogleIdToken.Payload payload =
                    googleTokenService.verifyToken(request.getCredential());
            String email = payload.getEmail();
            String name = (String) payload.get("name");
            if (!Boolean.TRUE.equals(payload.getEmailVerified())) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                        .body("Google email is not verified");
            }
            UserEntry user = userrepo.findByEmail(email);
            if (user == null) {
                user = new UserEntry();
                user.setEmail(email);
                user.setUsername(name);
                user.setPassword(
                        passwordEncoder.encode(UUID.randomUUID().toString())
                );
                user.setRoles(Arrays.asList("USER"));
                userrepo.save(user);
            }
            String jwtToken = jwtUtil.generateToken(user.getUsername());
            return new ResponseEntity<>(jwtToken, HttpStatus.OK);
        } catch (Exception e) {
            log.error("Google login failed", e);
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body("Google authentication failed");
        }
    }
}
