package com.jobhook.Job_Portal.utility;

import com.jobhook.Job_Portal.entity.Sequence;
import com.jobhook.Job_Portal.exception.JobPortalException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.mongodb.core.FindAndModifyOptions;
import org.springframework.data.mongodb.core.MongoOperations;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;
import org.springframework.stereotype.Component;

import java.security.SecureRandom;

@Component
public class Utilities {

    private static MongoOperations mongoOperations;

    @Autowired
    public void setMongoOperations(MongoOperations mongoOperations) {
        Utilities.mongoOperations = mongoOperations;
    }

    public static Long getNextSequence(String key) throws JobPortalException {
        Query query = new Query(Criteria.where("_id").is(key));
        Update update = new Update().inc("seq", 1);
        FindAndModifyOptions options = new FindAndModifyOptions().returnNew(true).upsert(true);

        Sequence seq = mongoOperations.findAndModify(query, update, options, Sequence.class);
        if (seq == null) {
            throw new JobPortalException("Unable to get the sequence id for the key : " + key);
        }
        return Long.valueOf(seq.getSeq());
    }


    //OTP Generation function
    public static String generateOTP() {
        StringBuilder otp = new StringBuilder();
        SecureRandom random = new SecureRandom();
        for(int i = 0; i < 6; i++) otp.append(random.nextInt(10));
        return otp.toString();

    }
}
