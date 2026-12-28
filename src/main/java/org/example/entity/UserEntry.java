package org.example.entity;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.*;
import org.bson.types.ObjectId;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDate;
import java.util.List;

@Document(collection =  "user")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UserEntry {
    @Id
    private ObjectId id;
    @Indexed(unique = true)
    private String username;
    private String password;
    @Indexed(unique = true)
    private String email;
    private boolean sentimentAnalysis;
    private List<String> roles;
    private String fullName;
    private LocalDate createdAt;
    private long totalTokensConsumed = 0;
    private long tokensRemaining = 12000;
    private LocalDate tokenUsageDate;
}
