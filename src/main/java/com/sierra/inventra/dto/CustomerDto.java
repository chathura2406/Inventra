package com.sierra.inventra.dto;

import lombok.Data;

@Data
public class CustomerDto {
    private Integer cusVat;
    private String cusName;
    private String cusAddress;
    private String cusEmail;
    private String cusAccountNumber;
    private String cusAccountBranch;

}