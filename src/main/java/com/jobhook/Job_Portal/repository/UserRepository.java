package com.jobhook.Job_Portal.repository;

import com.jobhook.Job_Portal.entity.User;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface UserRepository extends MongoRepository<User, Long> {
    public Optional<User> findByEmail(String email);
}
