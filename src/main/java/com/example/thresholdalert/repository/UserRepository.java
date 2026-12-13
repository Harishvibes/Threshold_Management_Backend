package com.example.thresholdalert.repository;

import com.example.thresholdalert.model.User;
import com.example.thresholdalert.model.enums.Role;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.Optional;

public interface UserRepository extends MongoRepository<User, String> {

    Optional<User> findByEmail(String email);

    boolean existsByEmail(String email);

    long countByRole(Role role);
}
