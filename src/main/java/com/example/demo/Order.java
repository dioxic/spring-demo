package com.example.demo;

import org.bson.codecs.pojo.annotations.BsonId;
import org.bson.types.ObjectId;
import org.springframework.data.annotation.Id;

import java.util.UUID;

public record Order(@Id @BsonId ObjectId id, UUID userId, String desc, int quantity, double price) {
}
