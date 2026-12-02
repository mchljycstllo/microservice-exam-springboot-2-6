package com.exam.account.integration;

import java.math.BigDecimal;
import java.util.List;

import com.exam.account.dto.AccountCreationRequestDto;
import com.exam.account.entity.AccountEntity;
import com.exam.account.entity.CustomerEntity;
import com.exam.account.enums.AccountType;
import com.exam.account.repository.AccountRepository;
import com.exam.account.repository.CustomerRepository;
import com.exam.account.service.AccountService;
import com.fasterxml.jackson.databind.ObjectMapper;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(properties = {
    "spring.datasource.url=jdbc:h2:mem:accountintegrationdb;DB_CLOSE_ON_EXIT=FALSE",
    "spring.h2.console.enabled=false"
})
@AutoConfigureMockMvc
class AccountIntegrationTest {

  private static final String BASE_URL = "/api/v1/account";

  @Autowired
  private MockMvc mockMvc;

  @Autowired
  private ObjectMapper objectMapper;

  @Autowired
  private CustomerRepository customerRepository;

  @Autowired
  private AccountRepository accountRepository;

  @Autowired
  private AccountService accountService;

  private AccountCreationRequestDto request;

  @BeforeEach
  void setUp() {

    accountRepository.deleteAll();
    customerRepository.deleteAll();

    request = new AccountCreationRequestDto();

    request.setCustomerName("Juan Dela Cruz");
    request.setCustomerMobile("09123456789");
    request.setCustomerEmail("juan@example.com");
    request.setAddress1("San Fernando, Pampanga");
    request.setAddress2("Philippines");
    request.setAccountType("S");
  }

  @Test
  void shouldCreateAndInquireSavingsAccount() throws Exception {

    Long customerNumber = createAccount(request);

    assertPersistedAccount(customerNumber, AccountType.S);

    mockMvc.perform(get(BASE_URL + "/" + customerNumber))
        .andExpect(status().isFound())
        .andExpect(jsonPath("$.customerNumber")
            .value(customerNumber.toString()))
        .andExpect(jsonPath("$.customerName")
            .value("Juan Dela Cruz"))
        .andExpect(jsonPath("$.customerMobile")
            .value("09123456789"))
        .andExpect(jsonPath("$.customerEmail")
            .value("juan@example.com"))
        .andExpect(jsonPath("$.address1")
            .value("San Fernando, Pampanga"))
        .andExpect(jsonPath("$.address2")
            .value("Philippines"))
        .andExpect(jsonPath("$.savings.length()").value(1))
        .andExpect(jsonPath("$.savings[0].accountNumber")
            .isNumber())
        .andExpect(jsonPath("$.savings[0].accountType")
            .value("Savings"))
        .andExpect(jsonPath("$.savings[0].availableBalance")
            .value(0.0))
        .andExpect(jsonPath("$.checking").doesNotExist())
        .andExpect(jsonPath("$.transactionStatusCode")
            .value(302))
        .andExpect(jsonPath("$.transactionStatusDescription")
            .value("Customer Account found"));
  }

  @Test
  void shouldCreateAndInquireCheckingAccount() throws Exception {

    request.setAccountType("C");

    Long customerNumber = createAccount(request);

    assertPersistedAccount(customerNumber, AccountType.C);

    mockMvc.perform(get(BASE_URL + "/" + customerNumber))
        .andExpect(status().isFound())
        .andExpect(jsonPath("$.customerNumber")
            .value(customerNumber.toString()))
        .andExpect(jsonPath("$.checking.length()").value(1))
        .andExpect(jsonPath("$.checking[0].accountNumber")
            .isNumber())
        .andExpect(jsonPath("$.checking[0].accountType")
            .value("Checking"))
        .andExpect(jsonPath("$.checking[0].availableBalance")
            .value(0.0))
        .andExpect(jsonPath("$.savings").doesNotExist())
        .andExpect(jsonPath("$.transactionStatusCode")
            .value(302))
        .andExpect(jsonPath("$.transactionStatusDescription")
            .value("Customer Account found"));
  }

  @Test
  void shouldReturnBadRequestWhenEmailIsMissing() throws Exception {

    request.setCustomerEmail(null);

    assertCreationError("Email is required field");

    assertDatabaseCounts(0, 0);
  }

  @Test
  void shouldReturnBadRequestWhenEmailIsInvalid() throws Exception {

    request.setCustomerEmail("invalid-email");

    assertCreationError("Email is invalid");

    assertDatabaseCounts(0, 0);
  }

  @Test
  void shouldReturnBadRequestWhenAccountTypeIsInvalid() throws Exception {

    request.setAccountType("X");

    assertCreationError("Account type must be S or C");

    assertDatabaseCounts(0, 0);
  }

  @Test
  void shouldReturnUnauthorizedWhenCustomerDoesNotExist()
      throws Exception {

    mockMvc.perform(get(BASE_URL + "/" + Long.MAX_VALUE))
        .andExpect(status().isUnauthorized())
        .andExpect(jsonPath("$.transactionStatusCode")
            .value(401))
        .andExpect(jsonPath("$.transactionStatusDescription")
            .value("Customer not found"));
  }

  @Test
  void shouldRejectDuplicateMobileNumber() throws Exception {

    createAccount(request);

    request.setCustomerEmail("pedro@example.com");

    assertCreationError("Mobile number already exists");

    assertDatabaseCounts(1, 1);
  }

  @Test
  void shouldRejectDuplicateEmail() throws Exception {

    createAccount(request);

    request.setCustomerMobile("09987654321");

    assertCreationError("Email already exists");

    assertDatabaseCounts(1, 1);
  }

  @Test
  void shouldRejectDuplicateEmailRegardlessOfCase() throws Exception {

    createAccount(request);

    request.setCustomerMobile("09987654321");
    request.setCustomerEmail("JUAN@EXAMPLE.COM");

    assertCreationError("Email already exists");

    assertDatabaseCounts(1, 1);
  }

  @Test
  void shouldRejectDuplicateMobileWithWhitespace() throws Exception {

    createAccount(request);

    request.setCustomerMobile(" 09123456789 ");
    request.setCustomerEmail("pedro@example.com");

    assertCreationError("Mobile number already exists");

    assertDatabaseCounts(1, 1);
  }

  @Test
  void shouldCreateAccountWithoutOptionalAddress() throws Exception {

    request.setAddress2(null);

    Long customerNumber = createAccount(request);

    CustomerEntity customer = customerRepository
        .findById(customerNumber)
        .orElseThrow(AssertionError::new);

    assertNull(customer.getAddress2());

    assertDatabaseCounts(1, 1);
  }

  @Test
  void shouldKeepDifferentCustomerAccountsSeparate() throws Exception {

    Long firstCustomerNumber = createAccount(request);

    request.setCustomerName("Maria Santos");
    request.setCustomerMobile("09987654321");
    request.setCustomerEmail("maria@example.com");
    request.setAccountType("C");

    Long secondCustomerNumber = createAccount(request);

    assertNotEquals(
        firstCustomerNumber,
        secondCustomerNumber);

    assertPersistedAccount(
        firstCustomerNumber,
        AccountType.S);

    assertPersistedAccount(
        secondCustomerNumber,
        AccountType.C);

    mockMvc.perform(get(BASE_URL + "/" + firstCustomerNumber))
        .andExpect(status().isFound())
        .andExpect(jsonPath("$.customerName")
            .value("Juan Dela Cruz"))
        .andExpect(jsonPath("$.savings.length()").value(1))
        .andExpect(jsonPath("$.checking").doesNotExist());

    mockMvc.perform(get(BASE_URL + "/" + secondCustomerNumber))
        .andExpect(status().isFound())
        .andExpect(jsonPath("$.customerName")
            .value("Maria Santos"))
        .andExpect(jsonPath("$.checking.length()").value(1))
        .andExpect(jsonPath("$.savings").doesNotExist());

    assertDatabaseCounts(2, 2);
  }

  @Test
  void shouldRollbackCustomerWhenAccountCreationFails() {

    request.setAccountType("X");

    assertThrows(
        IllegalArgumentException.class,
        () -> accountService.createAccount(request));

    assertDatabaseCounts(0, 0);
  }

  private Long createAccount(
      AccountCreationRequestDto accountRequest) throws Exception {

    MvcResult result = mockMvc.perform(
        post(BASE_URL)
            .contentType(MediaType.APPLICATION_JSON)
            .content(
                objectMapper.writeValueAsString(accountRequest)))
        .andExpect(status().isCreated())
        .andExpect(jsonPath("$.customerNumber").isNumber())
        .andExpect(jsonPath("$.transactionStatusCode")
            .value(201))
        .andExpect(jsonPath("$.transactionStatusDescription")
            .value("Customer account created"))
        .andReturn();

    return objectMapper
        .readTree(result.getResponse().getContentAsString())
        .get("customerNumber")
        .asLong();
  }

  private void assertCreationError(
      String expectedMessage) throws Exception {

    mockMvc.perform(
        post(BASE_URL)
            .contentType(MediaType.APPLICATION_JSON)
            .content(objectMapper.writeValueAsString(request)))
        .andExpect(status().isBadRequest())
        .andExpect(jsonPath("$.transactionStatusCode")
            .value(400))
        .andExpect(jsonPath("$.transactionStatusDescription")
            .value(expectedMessage))
        .andExpect(jsonPath("$.customerNumber").doesNotExist());
  }

  private void assertPersistedAccount(
      Long customerNumber,
      AccountType expectedType) {

    assertTrue(
        customerRepository.findById(customerNumber).isPresent());

    List<AccountEntity> accounts = accountRepository.findByCustomer_CustomerNumber(
        customerNumber);

    assertEquals(1, accounts.size());

    AccountEntity account = accounts.get(0);

    assertNotNull(account.getAccountNumber());

    assertEquals(
        expectedType,
        account.getAccountType());

    assertEquals(
        new BigDecimal("0.00"),
        account.getAvailableBalance());
  }

  private void assertDatabaseCounts(
      long expectedCustomers,
      long expectedAccounts) {

    assertEquals(
        expectedCustomers,
        customerRepository.count());

    assertEquals(
        expectedAccounts,
        accountRepository.count());
  }
}