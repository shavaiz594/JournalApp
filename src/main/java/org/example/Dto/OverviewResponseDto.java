package org.example.Dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.example.Enums.Sentiment;
@Data
@AllArgsConstructor
@NoArgsConstructor
public class OverviewResponseDto {
    private Sentiment recentMood;
    private JournalEntryResponse recentEntry;
    private String aiReflection;
    private Long count;
    private String fullName;
}
