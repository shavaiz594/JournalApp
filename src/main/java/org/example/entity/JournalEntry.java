package org.example.entity;

import lombok.Data;
import lombok.NoArgsConstructor;
import org.bson.types.ObjectId;
import org.example.Enums.Sentiment;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDateTime;


@Document(collection = "journalEntry")
@Data
@NoArgsConstructor
public class JournalEntry {
    @Id
    private ObjectId id;
    @Indexed
    private ObjectId userId;
    private String name;
    private String content;
    private LocalDateTime date;
    private Sentiment mood;
}
