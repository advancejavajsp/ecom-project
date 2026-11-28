package com.jsp.ecom_app.dto;

import com.jsp.ecom_app.entity.Role;
import com.jsp.ecom_app.entity.User;
import jakarta.persistence.Column;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class UserResponse {


    private Long id;
    private String name;
    private String email;
    private String phone;
    private Role role;

    public UserResponse(User user) {
        id=user.getId();
        name=user.getName();
        email=user.getEmail();
        phone=user.getPhone();
        role=user.getRole();

    }
}
