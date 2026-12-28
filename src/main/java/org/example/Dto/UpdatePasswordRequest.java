package org.example.Dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class UpdatePasswordRequest {
    @NotBlank
    @Size(min=4,max=16)
    private String oldPassword;
    @NotBlank
    @Size(min=4,max=16)
    private String newPassword;
}
