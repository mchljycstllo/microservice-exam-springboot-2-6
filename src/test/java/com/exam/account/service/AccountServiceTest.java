package com.exam.account.service;

import java.math.BigDecimal;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import com.exam.account.adapter.AccountAdapter;
import com.exam.account.adapter.CustomerAdapter;
import com.exam.account.dto.AccountCreationRequestDto;
import com.exam.account.dto.AccountCreationResponseDto;
import com.exam.account.dto.AccountInquiryResponseDto;
import com.exam.account.entity.AccountEntity;
import com.exam.account.entity.CustomerEntity;
import com.exam.account.exception.CustomerNotFoundException;
import com.exam.account.exception.DuplicateCustomerException;
import com.exam.account.repository.AccountRepository;
import com.exam.account.repository.CustomerRepository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AccountServiceTest {

  @Mock
  private CustomerRepository customerRepository;

  @Mock
  private AccountRepository accountRepository;

  @Mock
  private CustomerAdapter customerAdapter;

  @Mock
  private AccountAdapter accountAdapter;

  @InjectMocks
  private AccountService accountService;

  private AccountCreationRequestDto request;
  private CustomerEntity customer;
  private AccountEntity account;

  @BeforeEach
  void setUp() {

    request = new AccountCreationRequestDto();
    request.setCustomerName("Juan Dela Cruz");
    request.setCustomerMobile("09123456789");
    request.setCustomerEmail("juan@example.com");
    request.setAddress1("San Fernando, Pampanga");
    request.setAddress2("Philippines");
    request.setAccountType("S");

    customer = new CustomerEntity();
    customer.setCustomerNumber(1L);
    customer.setCustomerName(request.getCustomerName());
    customer.setCustomerMobile(request.getCustomerMobile());
    customer.setCustomerEmail(request.getCustomerEmail());
    customer.setAddress1(request.getAddress1());
    customer.setAddress2(request.getAddress2());

    account = new AccountEntity();
    account.setAccountNumber(1L);
    account.setCustomer(customer);
    account.setAvailableBalance(new BigDecimal("0.00"));
  }

  @Test
  void shouldCreateSavingsAccountSuccessfully() {

    assertSuccessfulAccountCreation("S");
  }

  @Test
  void shouldCreateCheckingAccountSuccessfully() {

    assertSuccessfulAccountCreation("C");
  }

  @Test
  void shouldRejectDuplicateMobileNumber() {

    when(customerAdapter.toEntity(request))
        .thenReturn(customer);

    when(customerRepository.existsByCustomerMobile(
        "09123456789"))
        .thenReturn(true);

    DuplicateCustomerException exception = assertThrows(
        DuplicateCustomerException.class,
        () -> accountService.createAccount(request));

    assertEquals(
        "Mobile number already exists",
        exception.getMessage());

    verify(customerRepository, never())
        .existsByCustomerEmail(anyString());

    verify(customerRepository, never())
        .save(any(CustomerEntity.class));

    verifyNoInteractions(accountRepository);
  }

  @Test
  void shouldRejectDuplicateEmail() {

    when(customerAdapter.toEntity(request))
        .thenReturn(customer);

    when(customerRepository.existsByCustomerMobile(
        "09123456789"))
        .thenReturn(false);

    when(customerRepository.existsByCustomerEmail(
        "juan@example.com"))
        .thenReturn(true);

    DuplicateCustomerException exception = assertThrows(
        DuplicateCustomerException.class,
        () -> accountService.createAccount(request));

    assertEquals(
        "Email already exists",
        exception.getMessage());

    verify(customerRepository, never())
        .save(any(CustomerEntity.class));

    verifyNoInteractions(accountRepository);
  }

  @Test
  void shouldPrioritizeMobileWhenDuplicateMobileIsDetected() {

    when(customerAdapter.toEntity(request))
        .thenReturn(customer);

    when(customerRepository.existsByCustomerMobile(
        "09123456789"))
        .thenReturn(true);

    DuplicateCustomerException exception = assertThrows(
        DuplicateCustomerException.class,
        () -> accountService.createAccount(request));

    assertEquals(
        "Mobile number already exists",
        exception.getMessage());

    verify(customerRepository, never())
        .existsByCustomerEmail(anyString());

    verify(customerRepository, never())
        .save(any(CustomerEntity.class));

    verifyNoInteractions(accountRepository);
  }

  @Test
  void shouldNormalizeEmailBeforeValidation() {

    customer.setCustomerEmail("JUAN@EXAMPLE.COM");

    when(customerAdapter.toEntity(request))
        .thenReturn(customer);

    when(customerRepository.existsByCustomerEmail(
        "juan@example.com"))
        .thenReturn(true);

    DuplicateCustomerException exception = assertThrows(
        DuplicateCustomerException.class,
        () -> accountService.createAccount(request));

    assertEquals(
        "Email already exists",
        exception.getMessage());

    assertEquals(
        "juan@example.com",
        customer.getCustomerEmail());

    verify(customerRepository)
        .existsByCustomerEmail("juan@example.com");

    verify(customerRepository, never())
        .save(any(CustomerEntity.class));

    verifyNoInteractions(accountRepository);
  }

  @Test
  void shouldNormalizeMobileBeforeValidation() {

    customer.setCustomerMobile(" 09123456789 ");

    when(customerAdapter.toEntity(request))
        .thenReturn(customer);

    when(customerRepository.existsByCustomerMobile(
        "09123456789"))
        .thenReturn(true);

    DuplicateCustomerException exception = assertThrows(
        DuplicateCustomerException.class,
        () -> accountService.createAccount(request));

    assertEquals(
        "Mobile number already exists",
        exception.getMessage());

    assertEquals(
        "09123456789",
        customer.getCustomerMobile());

    verify(customerRepository)
        .existsByCustomerMobile("09123456789");

    verify(customerRepository, never())
        .save(any(CustomerEntity.class));

    verifyNoInteractions(accountRepository);
  }

  @Test
  void shouldInquireCustomerAccountSuccessfully() {

    List<AccountEntity> accounts = Collections.singletonList(account);

    AccountInquiryResponseDto expectedResponse = AccountInquiryResponseDto.builder()
        .customerNumber("1")
        .customerName("Juan Dela Cruz")
        .transactionStatusCode(302)
        .transactionStatusDescription(
            "Customer Account found")
        .build();

    when(customerRepository.findById(1L))
        .thenReturn(Optional.of(customer));

    when(accountRepository.findByCustomer_CustomerNumber(1L))
        .thenReturn(accounts);

    when(customerAdapter.toInquiryResponse(customer, accounts))
        .thenReturn(expectedResponse);

    AccountInquiryResponseDto response = accountService.inquireAccount(1L);

    assertNotNull(response);
    assertEquals("1", response.getCustomerNumber());
    assertEquals(302, response.getTransactionStatusCode());

    assertEquals(
        "Customer Account found",
        response.getTransactionStatusDescription());

    verify(customerRepository).findById(1L);

    verify(accountRepository)
        .findByCustomer_CustomerNumber(1L);

    verify(customerAdapter)
        .toInquiryResponse(customer, accounts);
  }

  @Test
  void shouldThrowExceptionWhenCustomerNotFound() {

    when(customerRepository.findById(999L))
        .thenReturn(Optional.empty());

    CustomerNotFoundException exception = assertThrows(
        CustomerNotFoundException.class,
        () -> accountService.inquireAccount(999L));

    assertEquals(
        "Customer not found",
        exception.getMessage());

    verify(customerRepository).findById(999L);

    verifyNoInteractions(accountRepository);
    verifyNoInteractions(customerAdapter);
  }

  private void assertSuccessfulAccountCreation(
      String accountType) {

    request.setAccountType(accountType);

    AccountCreationResponseDto expectedResponse = AccountCreationResponseDto.builder()
        .customerNumber(1L)
        .transactionStatusCode(201)
        .transactionStatusDescription(
            "Customer account created")
        .build();

    when(customerAdapter.toEntity(request))
        .thenReturn(customer);

    when(customerRepository.existsByCustomerMobile(
        customer.getCustomerMobile()))
        .thenReturn(false);

    when(customerRepository.existsByCustomerEmail(
        customer.getCustomerEmail()))
        .thenReturn(false);

    when(customerRepository.save(customer))
        .thenReturn(customer);

    when(accountAdapter.toEntity(
        request,
        customer,
        new BigDecimal("0.00")))
        .thenReturn(account);

    when(customerAdapter.toCreationResponse(customer))
        .thenReturn(expectedResponse);

    AccountCreationResponseDto response = accountService.createAccount(request);

    assertNotNull(response);
    assertEquals(Long.valueOf(1L), response.getCustomerNumber());
    assertEquals(201, response.getTransactionStatusCode());

    assertEquals(
        "Customer account created",
        response.getTransactionStatusDescription());

    verify(customerRepository).save(customer);

    verify(accountAdapter).toEntity(
        request,
        customer,
        new BigDecimal("0.00"));

    verify(accountRepository).save(account);

    verify(customerAdapter).toCreationResponse(customer);
  }
}