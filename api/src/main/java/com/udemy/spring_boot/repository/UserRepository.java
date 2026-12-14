package com.udemy.spring_boot.repository;

import com.udemy.spring_boot.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

// não precisa @Repository, o JPA ja identifica isso
public interface UserRepository extends JpaRepository<User, Long> {

    // Tinha implementações próprias do JPA, mas por motivos de estudo:
    @Query("SELECT u FROM User u WHERE u.userName = :userName")
    User findByUsername(@Param("userName") String userName);
}
