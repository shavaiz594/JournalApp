package org.example.repository;

import org.example.entity.RevokedToken;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface RevokedTokenRepository
        extends MongoRepository<RevokedToken, String> {

}
