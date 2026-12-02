package com.exam.account.controller;

import java.math.BigDecimal;
import java.util.Collections;

import com.exam.account.dto.AccountCreationRequestDto;
import com.exam.account.dto.AccountCreationResponseDto;
import com.exam.account.dto.AccountInquiryResponseDto;
import com.exam.account.dto.AccountDto;
import com.exam.account.exception.CustomerNotFoundException;
import com.exam.account.exception.DuplicateCustomerException;
import com.exam.account.service.AccountService;
import com.fasterxml.jackson.databind.ObjectMapper;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(AccountController.class)
class AccountControllerTest {

  private static final String BASE_URL = "/api/v1/account";

  @Autowired
  private MockMvc mockMvc;

  @Autowired
  private ObjectMapper objectMapper;

  @MockBean
  private AccountService accountService;

  private AccountCreationRequestDto request;

  @BeforeEach
  void setUp() {

    request = new AccountCreationRequestDto();
    request.setCustomerName("Juan Dela Cruz");
    request.setCustomerMobile("09123456789");
    request.setCustomerEmail("juan@example.com");
    request.setAddress1("San Fernando, Pampanga");
    request.setAddress2("Philippines");
    request.setAccountType("S");
  }

  @Test
  void shouldCreateSavingsAccountSuccessfully() throws Exception {

    assertSuccessfulAccountCreation("S");
  }

  @Test
  void shouldCreateCheckingAccountSuccessfully() throws Exception {

    assertSuccessfulAccountCreation("C");
  }

  @Test
  void shouldReturnBadRequestWhenEmailIsMissing() throws Exception {

    request.setCustomerEmail(null);

    assertValidationError("Email is required field");
  }

  @Test
  void shouldReturnBadRequestWhenEmailIsInvalid() throws Exception {

    request.setCustomerEmail("invalid-email");

    assertValidationError("Email is invalid");
  }

  @Test
  void shouldReturnBadRequestWhenCustomerNameIsMissing() throws Exception {

    request.setCustomerName(null);

    assertValidationError("Customer name is required field");
  }

  @Test
  void shouldReturnBadRequestWhenMobileIsMissing() throws Exception {

    request.setCustomerMobile(null);

    assertValidationError("Mobile is required field");
  }

  @Test
  void shouldReturnBadRequestWhenAddressIsMissing() throws Exception {

    request.setAddress1(null);

    assertValidationError("Address1 is required field");
  }

  @Test
  void shouldReturnBadRequestWhenAccountTypeIsMissing() throws Exception {

    request.setAccountType(null);

    assertValidationError("Account type is required field");
  }

  @Test
  void shouldReturnBadRequestWhenAccountTypeIsInvalid() throws Exception {

    request.setAccountType("X");

    assertValidationError("Account type must be S or C");
  }

  @Test
  void shouldReturnBadRequestWhenCustomerNameExceedsLimit() throws Exception {

    request.setCustomerName(
        String.join("", Collections.nCopies(51, "A")));

    assertValidationError(
        "Customer name must not exceed 50 characters");
  }

  @Test
  void shouldReturnBadRequestWhenMobileAlreadyExists() throws Exception {

    when(accountService.createAccount(
        any(AccountCreationRequestDto.class)))
        .thenThrow(new DuplicateCustomerException(
            "Mobile number already exists"));

    mockMvc.perform(post(BASE_URL)
        .contentType(MediaType.APPLICATION_JSON)
        .content(objectMapper.writeValueAsString(request)))
        .andExpect(status().isBadRequest())
        .andExpect(jsonPath("$.transactionStatusCode").value(400))
        .andExpect(jsonPath("$.transactionStatusDescription")
            .value("Mobile number already exists"))
        .andExpect(jsonPath("$.customerNumber").doesNotExist());
  }

  @Test
  void shouldReturnBadRequestWhenEmailAlreadyExists() throws Exception {

    when(accountService.createAccount(
        any(AccountCreationRequestDto.class)))
        .thenThrow(new DuplicateCustomerException(
            "Email already exists"));

    mockMvc.perform(post(BASE_URL)
        .contentType(MediaType.APPLICATION_JSON)
        .content(objectMapper.writeValueAsString(request)))
        .andExpect(status().isBadRequest())
        .andExpect(jsonPath("$.transactionStatusCode").value(400))
        .andExpect(jsonPath("$.transactionStatusDescription")
            .value("Email already exists"))
        .andExpect(jsonPath("$.customerNumber").doesNotExist());
  }

  @Test
  void shouldInquireSavingsAccountSuccessfully() throws Exception {

    AccountDto savings = AccountDto.builder()
        .accountNumber(1L)
        .accountType("Savings")
        .availableBalance(new BigDecimal("0.00"))
        .build();

    AccountInquiryResponseDto response = createInquiryResponse();

    response.setSavings(
        Collections.singletonList(savings));

    response.setChecking(Collections.emptyList());

    when(accountService.inquireAccount(1L))
        .thenReturn(response);

    mockMvc.perform(get(BASE_URL + "/1"))
        .andExpect(status().isFound())
        .andExpect(jsonPath("$.customerNumber").isString())
        .andExpect(jsonPath("$.customerNumber").value("1"))
        .andExpect(jsonPath("$.customerName").value("Juan Dela Cruz"))
        .andExpect(jsonPath("$.customerMobile").value("09123456789"))
        .andExpect(jsonPath("$.customerEmail").value("juan@example.com"))
        .andExpect(jsonPath("$.address1").value("San Fernando, Pampanga"))
        .andExpect(jsonPath("$.address2").value("Philippines"))
        .andExpect(jsonPath("$.savings").isArray())
        .andExpect(jsonPath("$.savings.length()").value(1))
        .andExpect(jsonPath("$.savings[0].accountNumber").value(1))
        .andExpect(jsonPath("$.savings[0].accountType").value("Savings"))
        .andExpect(jsonPath("$.savings[0].availableBalance").value(0.0))
        .andExpect(jsonPath("$.checking").doesNotExist())
        .andExpect(jsonPath("$.transactionStatusCode").value(302))
        .andExpect(jsonPath("$.transactionStatusDescription")
            .value("Customer Account found"));

    verify(accountService).inquireAccount(1L);
  }

  @Test
  void shouldInquireCheckingAccountSuccessfully() throws Exception {

    AccountDto checking = AccountDto.builder()
        .accountNumber(2L)
        .accountType("Checking")
        .availableBalance(new BigDecimal("0.00"))
        .build();

    AccountInquiryResponseDto response = createInquiryResponse();

    response.setSavings(Collections.emptyList());

    response.setChecking(
        Collections.singletonList(checking));

    when(accountService.inquireAccount(1L))
        .thenReturn(response);

    mockMvc.perform(get(BASE_URL + "/1"))
        .andExpect(status().isFound())
        .andExpect(jsonPath("$.customerNumber").value("1"))
        .andExpect(jsonPath("$.checking").isArray())
        .andExpect(jsonPath("$.checking.length()").value(1))
        .andExpect(jsonPath("$.checking[0].accountNumber").value(2))
        .andExpect(jsonPath("$.checking[0].accountType").value("Checking"))
        .andExpect(jsonPath("$.checking[0].availableBalance").value(0.0))
        .andExpect(jsonPath("$.savings").doesNotExist())
        .andExpect(jsonPath("$.transactionStatusCode").value(302))
        .andExpect(jsonPath("$.transactionStatusDescription")
            .value("Customer Account found"));

    verify(accountService).inquireAccount(1L);
  }

  @Test
  void shouldReturnUnauthorizedWhenCustomerNotFound() throws Exception {

    when(accountService.inquireAccount(999L))
        .thenThrow(new CustomerNotFoundException());

    mockMvc.perform(get(BASE_URL + "/999"))
        .andExpect(status().isUnauthorized())
        .andExpect(jsonPath("$.transactionStatusCode").value(401))
        .andExpect(jsonPath("$.transactionStatusDescription")
            .value("Customer not found"));

    verify(accountService).inquireAccount(999L);
  }

  @Test
  void shouldReturnBadRequestWhenCustomerNumberIsInvalid() throws Exception {

    mockMvc.perform(get(BASE_URL + "/abc"))
        .andExpect(status().isBadRequest())
        .andExpect(jsonPath("$.transactionStatusCode").value(400))
        .andExpect(jsonPath("$.transactionStatusDescription")
            .value("Invalid customerNumber"));

    verifyNoInteractions(accountService);
  }

  @Test
  void shouldReturnBadRequestWhenJsonIsMalformed() throws Exception {

    mockMvc.perform(post(BASE_URL)
        .contentType(MediaType.APPLICATION_JSON)
        .content("{invalid-json"))
        .andExpect(status().isBadRequest())
        .andExpect(jsonPath("$.transactionStatusCode").value(400))
        .andExpect(jsonPath("$.transactionStatusDescription")
            .value("Invalid request body"));

    verifyNoInteractions(accountService);
  }

  @Test
  void shouldCreateAccountWithoutOptionalAddress() throws Exception {

    request.setAddress2(null);

    assertSuccessfulAccountCreation("S");
  }

  private void assertSuccessfulAccountCreation(
      String accountType) throws Exception {

    request.setAccountType(accountType);

    AccountCreationResponseDto response = AccountCreationResponseDto.builder()
        .customerNumber(1L)
        .transactionStatusCode(201)
        .transactionStatusDescription(
            "Customer account created")
        .build();

    when(accountService.createAccount(
        any(AccountCreationRequestDto.class)))
        .thenReturn(response);

    mockMvc.perform(post(BASE_URL)
        .contentType(MediaType.APPLICATION_JSON)
        .content(objectMapper.writeValueAsString(request)))
        .andExpect(status().isCreated())
        .andExpect(jsonPath("$.customerNumber").isNumber())
        .andExpect(jsonPath("$.customerNumber").value(1))
        .andExpect(jsonPath("$.transactionStatusCode").value(201))
        .andExpect(jsonPath("$.transactionStatusDescription")
            .value("Customer account created"));

    verify(accountService).createAccount(
        argThat(actual -> accountType.equals(actual.getAccountType())));
  }

  private void assertValidationError(
      String expectedMessage) throws Exception {

    mockMvc.perform(post(BASE_URL)
        .contentType(MediaType.APPLICATION_JSON)
        .content(objectMapper.writeValueAsString(request)))
        .andExpect(status().isBadRequest())
        .andExpect(jsonPath("$.transactionStatusCode").value(400))
        .andExpect(jsonPath("$.transactionStatusDescription")
            .value(expectedMessage))
        .andExpect(jsonPath("$.customerNumber").doesNotExist());

    verifyNoInteractions(accountService);
  }

  private AccountInquiryResponseDto createInquiryResponse() {

    return AccountInquiryResponseDto.builder()
        .customerNumber("1")
        .customerName("Juan Dela Cruz")
        .customerMobile("09123456789")
        .customerEmail("juan@example.com")
        .address1("San Fernando, Pampanga")
        .address2("Philippines")
        .transactionStatusCode(302)
        .transactionStatusDescription("Customer Account found")
        .build();
  }
}