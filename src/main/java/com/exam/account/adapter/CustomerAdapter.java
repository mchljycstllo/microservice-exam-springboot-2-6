package com.exam.account.adapter;

import java.util.List;
import java.util.stream.Collectors;

import com.exam.account.dto.AccountCreationRequestDto;
import com.exam.account.dto.AccountCreationResponseDto;
import com.exam.account.dto.AccountInquiryResponseDto;
import com.exam.account.dto.AccountDto;
import com.exam.account.entity.CustomerEntity;
import com.exam.account.entity.AccountEntity;
import com.exam.account.enums.AccountType;

import lombok.RequiredArgsConstructor;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class CustomerAdapter {

  private final AccountAdapter accountAdapter;

  public CustomerEntity toEntity(AccountCreationRequestDto request) {

    CustomerEntity customer = new CustomerEntity();

    customer.setCustomerName(request.getCustomerName());
    customer.setCustomerMobile(request.getCustomerMobile());
    customer.setCustomerEmail(request.getCustomerEmail());
    customer.setAddress1(request.getAddress1());
    customer.setAddress2(request.getAddress2());

    return customer;
  }

  public AccountCreationResponseDto toCreationResponse(
      CustomerEntity customer) {

    return AccountCreationResponseDto.builder()
        .customerNumber(customer.getCustomerNumber())
        .transactionStatusCode(HttpStatus.CREATED.value())
        .transactionStatusDescription("Customer account created")
        .build();
  }

  public AccountInquiryResponseDto toInquiryResponse(
      CustomerEntity customer,
      List<AccountEntity> accounts) {

    List<AccountDto> savings = accounts.stream()
        .filter(account -> account.getAccountType() == AccountType.S)
        .map(accountAdapter::toDto)
        .collect(Collectors.toList());

    List<AccountDto> checking = accounts.stream()
        .filter(account -> account.getAccountType() == AccountType.C)
        .map(accountAdapter::toDto)
        .collect(Collectors.toList());

    return AccountInquiryResponseDto.builder()
        .customerNumber(String.valueOf(customer.getCustomerNumber()))
        .customerName(customer.getCustomerName())
        .customerMobile(customer.getCustomerMobile())
        .customerEmail(customer.getCustomerEmail())
        .address1(customer.getAddress1())
        .address2(customer.getAddress2())
        .savings(savings)
        .checking(checking)
        .transactionStatusCode(HttpStatus.FOUND.value())
        .transactionStatusDescription("Customer Account found")
        .build();
  }
}