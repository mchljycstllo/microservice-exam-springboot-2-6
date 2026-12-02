package com.exam.account.service;

import java.math.BigDecimal;
import java.util.List;

import com.exam.account.adapter.AccountAdapter;
import com.exam.account.adapter.CustomerAdapter;
import com.exam.account.dto.AccountCreationRequestDto;
import com.exam.account.dto.AccountCreationResponseDto;
import com.exam.account.dto.AccountInquiryResponseDto;
import com.exam.account.entity.AccountEntity;
import com.exam.account.entity.CustomerEntity;
import com.exam.account.exception.CustomerNotFoundException;
import com.exam.account.repository.AccountRepository;
import com.exam.account.repository.CustomerRepository;

import lombok.RequiredArgsConstructor;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AccountService {

  private static final BigDecimal INITIAL_BALANCE = new BigDecimal("0.00");

  private final CustomerRepository customerRepository;
  private final AccountRepository accountRepository;
  private final CustomerAdapter customerAdapter;
  private final AccountAdapter accountAdapter;

  @Transactional
  public AccountCreationResponseDto createAccount(
      AccountCreationRequestDto request) {

    CustomerEntity customer = customerAdapter.toEntity(request);

    CustomerEntity savedCustomer = customerRepository.save(customer);

    AccountEntity account = accountAdapter.toEntity(
        request,
        savedCustomer,
        INITIAL_BALANCE);

    accountRepository.save(account);

    return customerAdapter.toCreationResponse(savedCustomer);
  }

  @Transactional(readOnly = true)
  public AccountInquiryResponseDto inquireAccount(
      Long customerNumber) {

    CustomerEntity customer = customerRepository
        .findById(customerNumber)
        .orElseThrow(CustomerNotFoundException::new);

    List<AccountEntity> accounts = accountRepository
        .findByCustomer_CustomerNumber(customerNumber);

    return customerAdapter.toInquiryResponse(
        customer,
        accounts);
  }
}