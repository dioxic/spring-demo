package com.example.demo;

import org.bson.codecs.pojo.annotations.BsonId;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.util.Date;
import java.util.UUID;

@Document(collection = "user")
public record User(@BsonId @Id UUID id, String firstName, String lastName, int age, String email, Date dob) {
}
