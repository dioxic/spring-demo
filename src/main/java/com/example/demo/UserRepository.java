package com.example.demo;

import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.repository.PagingAndSortingRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface UserRepository extends MongoRepository<User, UUID>, UserRepositoryCustom {

    // Custom query methods
    List<User> findByLastName(String lastName);

    Optional<User> findByEmail(String email);

    List<User> findByAgeGreaterThan(int age);

    List<User> findByFirstNameContainingIgnoreCase(String firstName);
}