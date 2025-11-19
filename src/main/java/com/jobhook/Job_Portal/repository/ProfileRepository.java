package com.jobhook.Job_Portal.repository;

import com.jobhook.Job_Portal.entity.Profile;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface ProfileRepository  extends MongoRepository<Profile, Long> {
}
