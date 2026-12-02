package com.exam.account.adapter;

import java.math.BigDecimal;

import com.exam.account.dto.AccountCreationRequestDto;
import com.exam.account.dto.AccountDto;
import com.exam.account.entity.AccountEntity;
import com.exam.account.entity.CustomerEntity;
import com.exam.account.enums.AccountType;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class AccountAdapterTest {

  private AccountAdapter accountAdapter;
  private AccountCreationRequestDto request;
  private CustomerEntity customer;

  @BeforeEach
  void setUp() {

    accountAdapter = new AccountAdapter();

    request = new AccountCreationRequestDto();

    customer = new CustomerEntity();
    customer.setCustomerNumber(1L);
    customer.setCustomerName("Juan Dela Cruz");
  }

  @Test
  void shouldMapSavingsRequestToAccountEntity() {

    request.setAccountType("S");

    BigDecimal initialBalance = new BigDecimal("0.00");

    AccountEntity account = accountAdapter.toEntity(
        request,
        customer,
        initialBalance);

    assertNotNull(account);
    assertNull(account.getAccountNumber());
    assertSame(customer, account.getCustomer());
    assertEquals(AccountType.S, account.getAccountType());
    assertEquals(initialBalance, account.getAvailableBalance());
  }

  @Test
  void shouldMapCheckingRequestToAccountEntity() {

    request.setAccountType("C");

    BigDecimal initialBalance = new BigDecimal("0.00");

    AccountEntity account = accountAdapter.toEntity(
        request,
        customer,
        initialBalance);

    assertNotNull(account);
    assertNull(account.getAccountNumber());
    assertSame(customer, account.getCustomer());
    assertEquals(AccountType.C, account.getAccountType());
    assertEquals(initialBalance, account.getAvailableBalance());
  }

  @Test
  void shouldMapSavingsEntityToAccountDto() {

    AccountEntity account = new AccountEntity();
    account.setAccountNumber(1L);
    account.setCustomer(customer);
    account.setAccountType(AccountType.S);
    account.setAvailableBalance(new BigDecimal("500.00"));

    AccountDto response = accountAdapter.toDto(account);

    assertNotNull(response);
    assertEquals(Long.valueOf(1L), response.getAccountNumber());
    assertEquals("Savings", response.getAccountType());

    assertEquals(
        new BigDecimal("500.00"),
        response.getAvailableBalance());
  }

  @Test
  void shouldMapCheckingEntityToAccountDto() {

    AccountEntity account = new AccountEntity();
    account.setAccountNumber(2L);
    account.setCustomer(customer);
    account.setAccountType(AccountType.C);
    account.setAvailableBalance(new BigDecimal("1000.00"));

    AccountDto response = accountAdapter.toDto(account);

    assertNotNull(response);
    assertEquals(Long.valueOf(2L), response.getAccountNumber());
    assertEquals("Checking", response.getAccountType());

    assertEquals(
        new BigDecimal("1000.00"),
        response.getAvailableBalance());
  }

  @Test
  void shouldRejectInvalidAccountType() {

    request.setAccountType("X");

    assertThrows(
        IllegalArgumentException.class,
        () -> accountAdapter.toEntity(
            request,
            customer,
            new BigDecimal("0.00")));
  }
}