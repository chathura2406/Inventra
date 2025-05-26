package com.inventra.inventorymanagement.dto;

import com.inventra.inventorymanagement.model.Role;
import lombok.Data;

@Data
public class SignupRequest {
    private String firstName;
    private String lastName;
    private String email;
    private String username;
    private String password;
    private String phoneNumber;
    private String address;
    private Role role;
}
