package com.example.demo;

import com.mongodb.client.model.Filters;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.stereotype.Repository;

@Repository
public class UserRepositoryImpl implements UserRepositoryCustom {

    @Autowired
    private MongoTemplate mongoTemplate;

    @Override
    public long countAllUsers() {
        // Count all documents in the users collection
        return mongoTemplate.count(new Query(), User.class);
    }

    @Override
    public long countUsersByAgeGreaterThan(int age) {
        // Create query with criteria
        Query query = new Query();
        query.addCriteria(Criteria.where("age").gt(age));

        return mongoTemplate.count(query, User.class);
    }

    @Override
    public long countUsersByLastName(String lastName) {
        // using native mongodb driver directly
        return mongoTemplate.execute(User.class, collection ->
                collection.countDocuments(Filters.eq("lastName", lastName))
        );
    }

    // Additional custom method using MongoTemplate
    public long countUsersByFirstNamePattern(String pattern) {
        Query query = new Query();
        query.addCriteria(Criteria.where("firstName").regex(pattern, "i")); // case-insensitive

        return mongoTemplate.count(query, User.class);
    }
}
