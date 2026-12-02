package com.exam.account.adapter;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.Collections;

import com.exam.account.dto.AccountCreationRequestDto;
import com.exam.account.dto.AccountCreationResponseDto;
import com.exam.account.dto.AccountInquiryResponseDto;
import com.exam.account.entity.AccountEntity;
import com.exam.account.entity.CustomerEntity;
import com.exam.account.enums.AccountType;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class CustomerAdapterTest {

  private CustomerAdapter customerAdapter;
  private AccountCreationRequestDto request;
  private CustomerEntity customer;

  @BeforeEach
  void setUp() {

    customerAdapter = new CustomerAdapter(
        new AccountAdapter());

    request = new AccountCreationRequestDto();
    request.setCustomerName("Juan Dela Cruz");
    request.setCustomerMobile("09123456789");
    request.setCustomerEmail("juan@example.com");
    request.setAddress1("San Fernando, Pampanga");
    request.setAddress2("Philippines");
    request.setAccountType("S");

    customer = customerAdapter.toEntity(request);
    customer.setCustomerNumber(1L);
  }

  @Test
  void shouldMapRequestToCustomerEntity() {

    CustomerEntity result = customerAdapter.toEntity(request);

    assertNotNull(result);
    assertNull(result.getCustomerNumber());
    assertEquals(request.getCustomerName(), result.getCustomerName());
    assertEquals(request.getCustomerMobile(), result.getCustomerMobile());
    assertEquals(request.getCustomerEmail(), result.getCustomerEmail());
    assertEquals(request.getAddress1(), result.getAddress1());
    assertEquals(request.getAddress2(), result.getAddress2());
  }

  @Test
  void shouldMapRequestWithoutOptionalAddress() {

    request.setAddress2(null);

    CustomerEntity result = customerAdapter.toEntity(request);

    assertNotNull(result);
    assertEquals(request.getAddress1(), result.getAddress1());
    assertNull(result.getAddress2());
  }

  @Test
  void shouldMapCustomerToCreationResponse() {

    AccountCreationResponseDto response = customerAdapter.toCreationResponse(customer);

    assertNotNull(response);
    assertEquals(Long.valueOf(1L), response.getCustomerNumber());
    assertEquals(201, response.getTransactionStatusCode());

    assertEquals(
        "Customer account created",
        response.getTransactionStatusDescription());
  }

  @Test
  void shouldMapCustomerWithSavingsAccount() {

    AccountEntity savings = createAccount(
        1L,
        AccountType.S,
        "500.00");

    AccountInquiryResponseDto response = customerAdapter.toInquiryResponse(
        customer,
        Collections.singletonList(savings));

    assertCustomerDetails(response);

    assertEquals(1, response.getSavings().size());
    assertTrue(response.getChecking().isEmpty());

    assertEquals(
        Long.valueOf(1L),
        response.getSavings().get(0).getAccountNumber());

    assertEquals(
        "Savings",
        response.getSavings().get(0).getAccountType());

    assertEquals(
        new BigDecimal("500.00"),
        response.getSavings().get(0).getAvailableBalance());
  }

  @Test
  void shouldMapCustomerWithCheckingAccount() {

    AccountEntity checking = createAccount(
        2L,
        AccountType.C,
        "1000.00");

    AccountInquiryResponseDto response = customerAdapter.toInquiryResponse(
        customer,
        Collections.singletonList(checking));

    assertCustomerDetails(response);

    assertTrue(response.getSavings().isEmpty());
    assertEquals(1, response.getChecking().size());

    assertEquals(
        Long.valueOf(2L),
        response.getChecking().get(0).getAccountNumber());

    assertEquals(
        "Checking",
        response.getChecking().get(0).getAccountType());

    assertEquals(
        new BigDecimal("1000.00"),
        response.getChecking().get(0).getAvailableBalance());
  }

  @Test
  void shouldSeparateSavingsAndCheckingAccounts() {

    AccountEntity savings = createAccount(
        1L,
        AccountType.S,
        "500.00");

    AccountEntity checking = createAccount(
        2L,
        AccountType.C,
        "1000.00");

    AccountEntity secondSavings = createAccount(
        3L,
        AccountType.S,
        "200.00");

    AccountInquiryResponseDto response = customerAdapter.toInquiryResponse(
        customer,
        Arrays.asList(savings, checking, secondSavings));

    assertCustomerDetails(response);

    assertEquals(2, response.getSavings().size());
    assertEquals(1, response.getChecking().size());

    assertTrue(
        response.getSavings().stream()
            .allMatch(account -> "Savings".equals(account.getAccountType())));

    assertTrue(
        response.getChecking().stream()
            .allMatch(account -> "Checking".equals(account.getAccountType())));
  }

  @Test
  void shouldMapCustomerWithoutAccounts() {

    AccountInquiryResponseDto response = customerAdapter.toInquiryResponse(
        customer,
        Collections.emptyList());

    assertCustomerDetails(response);

    assertNotNull(response.getSavings());
    assertNotNull(response.getChecking());
    assertTrue(response.getSavings().isEmpty());
    assertTrue(response.getChecking().isEmpty());
  }

  private AccountEntity createAccount(
      Long accountNumber,
      AccountType accountType,
      String balance) {

    AccountEntity account = new AccountEntity();
    account.setAccountNumber(accountNumber);
    account.setCustomer(customer);
    account.setAccountType(accountType);
    account.setAvailableBalance(new BigDecimal(balance));

    return account;
  }

  private void assertCustomerDetails(
      AccountInquiryResponseDto response) {

    assertNotNull(response);
    assertEquals("1", response.getCustomerNumber());
    assertEquals(customer.getCustomerName(), response.getCustomerName());
    assertEquals(customer.getCustomerMobile(), response.getCustomerMobile());
    assertEquals(customer.getCustomerEmail(), response.getCustomerEmail());
    assertEquals(customer.getAddress1(), response.getAddress1());
    assertEquals(customer.getAddress2(), response.getAddress2());
    assertEquals(302, response.getTransactionStatusCode());

    assertEquals(
        "Customer Account found",
        response.getTransactionStatusDescription());
  }
}