package com.jsp.ecom_app.service;

import com.jsp.ecom_app.entity.User;
import com.jsp.ecom_app.exception.DuplicateResourceException;
import com.jsp.ecom_app.exception.BusinessRuleViolationException;
import com.jsp.ecom_app.exception.InvalidCredentialsException;
import com.jsp.ecom_app.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;

    public User register(User user){
        if (user == null || user.getEmail() == null || user.getEmail().isBlank()
                || user.getPassword() == null || user.getPassword().isBlank()) {
            throw new BusinessRuleViolationException("Email and password are required");
        }
        if(userRepository.existsByEmail(user.getEmail())){
            throw new DuplicateResourceException("An account with this email already exists");
        }
        return userRepository.save(user);
    }

    public User login(String email,String password){
        if (email == null || email.isBlank() || password == null || password.isBlank()) {
            throw new BusinessRuleViolationException("Email and password are required");
        }
        return userRepository.findByEmailAndPassword(email, password)
                .orElseThrow(InvalidCredentialsException::new);
    }
}
