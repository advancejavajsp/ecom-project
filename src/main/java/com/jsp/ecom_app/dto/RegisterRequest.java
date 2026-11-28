package com.jsp.ecom_app.dto;

import com.jsp.ecom_app.entity.Role;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class RegisterRequest {

    private String name;
    private String email;
    private String phone;
    private Role role;
    private String password;
}
