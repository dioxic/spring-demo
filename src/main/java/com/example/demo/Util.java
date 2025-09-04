package com.example.demo;

import org.bson.types.ObjectId;

import java.util.Date;
import java.util.List;
import java.util.Random;
import java.util.UUID;

public class Util {

    private static final Random rnd = new Random();

    public static User randomUser() {
        String firstName = randomFrom(List.of("Mike", "Bob", "Sandeep", "Alice"));

        return new User(
                UUID.randomUUID(),
                firstName,
                randomFrom(List.of("Baker", "Knight", "Pink", "Gupta")),
                randomFrom(List.of(18, 21, 30, 45, 56, 78)),
                firstName + "@" + randomFrom(List.of("aol.com", "gmail.com", "hotmail.com")),
                new Date()
        );
    }

    public static Order randomOrder(UUID userId) {
        return new Order(
                ObjectId.get(),
                userId,
                "some order",
                rnd.nextInt(10),
                rnd.nextDouble(-0.0,1000.0)
        );
    }

    public static <T> T randomFrom(List<T> input) {
        int idx = rnd.nextInt(input.size());
        return input.get(idx);
    }
}
