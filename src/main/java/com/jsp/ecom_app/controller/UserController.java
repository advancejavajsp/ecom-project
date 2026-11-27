package com.jsp.ecom_app.controller;

import com.jsp.ecom_app.entity.User;
import com.jsp.ecom_app.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;
    @PostMapping("/register")
    public ResponseEntity<User> register(@Valid @RequestBody User user){

       return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(  userService.register(user));
    }

    @PostMapping("/login")
    public ResponseEntity<User> login(@RequestParam String email
            ,@RequestParam String password){

        return ResponseEntity
                .status(HttpStatus.OK)
                .body(  userService.login(email,password));
    }
}
