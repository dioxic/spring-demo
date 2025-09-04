package com.example.demo;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.mongodb.core.MongoTemplate;

import java.util.Date;
import java.util.List;
import java.util.Random;
import java.util.UUID;

@SpringBootTest
class DemoApplicationTests {

    @Autowired
    UserRepository repository;

    @Autowired
    MongoTemplate template;

    @Test
    void loadTestUsers() {
        template.dropCollection(User.class);

        for (int i = 0; i < 100; i++) {
            repository.insert(Util.randomUser());
        }
    }



}
