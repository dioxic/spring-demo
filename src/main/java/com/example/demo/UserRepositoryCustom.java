package com.example.demo;

public interface UserRepositoryCustom {

    long countAllUsers();
    long countUsersByAgeGreaterThan(int age);
    long countUsersByLastName(String lastName);

}
