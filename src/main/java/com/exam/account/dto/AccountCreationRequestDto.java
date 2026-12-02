package com.exam.account.dto;

import javax.validation.constraints.Email;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Pattern;
import javax.validation.constraints.Size;

import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;

@Getter
@Setter
@NoArgsConstructor
public class AccountCreationRequestDto {

  @NotBlank(message = "Customer name is required field")
  @Size(max = 50, message = "Customer name must not exceed 50 characters")
  private String customerName;

  @NotBlank(message = "Mobile is required field")
  @Size(max = 20, message = "Mobile must not exceed 20 characters")
  private String customerMobile;

  @NotBlank(message = "Email is required field")
  @Email(message = "Email is invalid")
  @Size(max = 50, message = "Email must not exceed 50 characters")
  private String customerEmail;

  @NotBlank(message = "Address1 is required field")
  @Size(max = 100, message = "Address1 must not exceed 100 characters")
  private String address1;

  @Size(max = 100, message = "Address2 must not exceed 100 characters")
  private String address2;

  @NotBlank(message = "Account type is required field")
  @Pattern(regexp = "^[SC]$", message = "Account type must be S or C")
  private String accountType;
}