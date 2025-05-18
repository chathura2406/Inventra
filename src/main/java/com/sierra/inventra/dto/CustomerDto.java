package com.sierra.inventra.dto;

import lombok.Data;

@Data
public class CustomerDto {
    private Integer customerVat;
    private String customerName;
    private String customerAddress;
    private String customerEmail;
    private String cusAccountNumber;
    private String cusAccountBranch;

}