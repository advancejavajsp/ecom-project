package com.jsp.ecom_app.controller;

import com.jsp.ecom_app.dto.RegisterRequest;
import com.jsp.ecom_app.dto.UserResponse;
import com.jsp.ecom_app.entity.User;
import com.jsp.ecom_app.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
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
    public ResponseEntity<UserResponse> register(@Valid @RequestBody RegisterRequest user){

       return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(  userService.register(user));
    }

    @Operation(summary = "user login")
    @ApiResponse(responseCode = "200",description = "on sucsesfull login")
    @ApiResponse(responseCode = "400",description = "incorrect email or password")
    @PostMapping("/login")
    public ResponseEntity<UserResponse> login(@RequestParam String email
            ,@RequestParam String password){

        return ResponseEntity
                .status(HttpStatus.OK)
                .body(  userService.login(email,password));
    }
}
