package org.example.Dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class UserSignup {
    @NotBlank
    private String username;
    @NotBlank
    @Size(min=4,max=16)
    private String password;
    @NotBlank
    @Email
    private String email;
    @NotBlank
    private String fullName;
}
