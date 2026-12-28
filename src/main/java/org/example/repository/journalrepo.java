package org.example.repository;

import org.bson.types.ObjectId;
import org.example.entity.JournalEntry;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Slice;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface journalrepo extends MongoRepository<JournalEntry, ObjectId> {
    Slice<JournalEntry> findByUserId(
            ObjectId userId,
            Pageable pageable
    );
    long countByUserId(ObjectId userId);
    Optional<JournalEntry> findFirstByUserIdOrderByDateDesc(ObjectId userId);
    List<JournalEntry> findTop4ByUserIdOrderByDateDesc(ObjectId userId);
}
