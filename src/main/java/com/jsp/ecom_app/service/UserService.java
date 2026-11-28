package com.jsp.ecom_app.service;

import com.jsp.ecom_app.dto.RegisterRequest;
import com.jsp.ecom_app.dto.UserResponse;
import com.jsp.ecom_app.entity.User;
import com.jsp.ecom_app.exception.DuplicateResourceException;
import com.jsp.ecom_app.exception.BusinessRuleViolationException;
import com.jsp.ecom_app.exception.InvalidCredentialsException;
import com.jsp.ecom_app.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    public UserResponse register(RegisterRequest request){

        if(userRepository.existsByEmail(request.getEmail())){
            throw new DuplicateResourceException("An account with this email already exists");
        }

        User user=new User();
        user.setName(request.getName());
        user.setEmail(request.getEmail());
        user.setPassword(passwordEncoder.encode( request.getPassword()));
        user.setPhone(request.getPhone());
        user.setRole(request.getRole());

        userRepository.save(user);

         return new UserResponse(user);
    }

    public UserResponse login(String email,String password){
        if (email == null || email.isBlank() || password == null || password.isBlank()) {
            throw new BusinessRuleViolationException("Email and password are required");
        }
        User user= userRepository.findByEmailAndPassword(email, password)
                .orElseThrow(InvalidCredentialsException::new);

        return new UserResponse(user);
    }
}
