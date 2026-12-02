package com.exam.account.dto;

import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import lombok.Builder;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AccountCreationResponseDto {

  private Long customerNumber;

  private int transactionStatusCode;

  private String transactionStatusDescription;
}