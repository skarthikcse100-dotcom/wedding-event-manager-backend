package com.wedding.eventmanager.repository;

import com.wedding.eventmanager.entity.User;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface UserRepository extends JpaRepository<User, String> {

    @Query("select e.id from User e")
    List<String> findAllIds();

    Optional<User> findFirstByEmailIgnoreCase(String email);

    boolean existsByEmailIgnoreCase(String email);

    Optional<User> findFirstByRoleIgnoreCaseAndUsernameIgnoreCase(String role, String username);

    boolean existsByRoleIgnoreCaseAndUsernameIgnoreCase(String role, String username);

}
