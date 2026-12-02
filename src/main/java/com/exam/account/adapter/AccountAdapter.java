package com.exam.account.adapter;

import java.math.BigDecimal;

import com.exam.account.dto.AccountCreationRequestDto;
import com.exam.account.dto.AccountDto;
import com.exam.account.entity.AccountEntity;
import com.exam.account.entity.CustomerEntity;
import com.exam.account.enums.AccountType;

import org.springframework.stereotype.Component;

@Component
public class AccountAdapter {

  public AccountEntity toEntity(
      AccountCreationRequestDto request,
      CustomerEntity customer,
      BigDecimal initialBalance) {

    AccountEntity account = new AccountEntity();

    account.setCustomer(customer);
    account.setAccountType(
        AccountType.valueOf(request.getAccountType()));
    account.setAvailableBalance(initialBalance);

    return account;
  }

  public AccountDto toDto(AccountEntity account) {

    return AccountDto.builder()
        .accountNumber(account.getAccountNumber())
        .accountType(account.getAccountType().getDescription())
        .availableBalance(account.getAvailableBalance())
        .build();
  }
}