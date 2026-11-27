package com.jsp.ecom_app.service;

import com.jsp.ecom_app.entity.User;
import com.jsp.ecom_app.exception.DuplicateResourceException;
import com.jsp.ecom_app.exception.ResourceNotFoundException;
import com.jsp.ecom_app.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;

    public User register(User user){
        if(userRepository.existsByEmail(user.getEmail())){
            throw new DuplicateResourceException("email already exist");
        }
        return userRepository.save(user);
    }

    public User login(String email,String password){

        Optional<User> op=userRepository.findByEmailAndPassword(email,password);
        if(op.isPresent()){
            return op.get();
        }
        throw new ResourceNotFoundException("user not found");
    }
}
