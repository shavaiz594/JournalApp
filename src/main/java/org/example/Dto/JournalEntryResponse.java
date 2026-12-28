package org.example.Dto;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.example.Enums.Sentiment;

import java.time.LocalDateTime;
@Data
@AllArgsConstructor
@NoArgsConstructor
public class JournalEntryResponse {
    private String name;
    private String content;
    private Sentiment mood;
    private LocalDateTime date;
    private String id;

}
