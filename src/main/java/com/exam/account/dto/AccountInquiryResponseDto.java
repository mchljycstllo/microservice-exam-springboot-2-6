package com.exam.account.dto;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonInclude;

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
public class AccountInquiryResponseDto {

  private String customerNumber;

  private String customerName;

  private String customerMobile;

  private String customerEmail;

  private String address1;

  private String address2;

  @JsonInclude(JsonInclude.Include.NON_EMPTY)
  private List<AccountDto> savings;

  @JsonInclude(JsonInclude.Include.NON_EMPTY)
  private List<AccountDto> checking;

  private int transactionStatusCode;

  private String transactionStatusDescription;
}