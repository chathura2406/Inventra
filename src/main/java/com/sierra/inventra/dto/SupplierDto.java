package com.sierra.inventra.dto;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;




@Data
@NoArgsConstructor
@AllArgsConstructor
public class SupplierDto {

    private String supName;
    private String supAddress;
    private Integer supVAT;
    private String supEmail;
    private String supAccountNumber;
    private String supAccountBranch;
}