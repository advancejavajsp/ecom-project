package com.jsp.ecom_app.repository;

import com.jsp.ecom_app.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {

//    @Query()
    boolean existsByEmail(String email);

//    @Query(.....where u.email=?1 and u.password=?2)
    Optional<User> findByEmailAndPassword(String email, String password);
}
