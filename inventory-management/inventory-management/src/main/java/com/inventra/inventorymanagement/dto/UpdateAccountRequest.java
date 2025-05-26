package com.inventra.inventorymanagement.dto;

import lombok.Data;

@Data
public class UpdateAccountRequest {
    private String name;
    private String firstName;
    private String lastName;
    private String email;
    private String password;
    private String phoneNumber;
    private String address;
}
