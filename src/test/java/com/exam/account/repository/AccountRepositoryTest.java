package com.exam.account.repository;

import java.math.BigDecimal;
import java.util.List;

import com.exam.account.entity.AccountEntity;
import com.exam.account.entity.CustomerEntity;
import com.exam.account.enums.AccountType;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;
import org.springframework.dao.DataIntegrityViolationException;

import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest
class AccountRepositoryTest {

  @Autowired
  private AccountRepository accountRepository;

  @Autowired
  private CustomerRepository customerRepository;

  @Autowired
  private TestEntityManager entityManager;

  private CustomerEntity customer;

  @BeforeEach
  void setUp() {

    customer = createCustomer(
        "Juan Dela Cruz",
        "09123456789",
        "juan@example.com");
  }

  @Test
  void shouldSaveSavingsAccountSuccessfully() {

    AccountEntity account = createAccount(
        customer,
        AccountType.S,
        new BigDecimal("0.00"));

    AccountEntity savedAccount = accountRepository.saveAndFlush(account);

    Long accountNumber = savedAccount.getAccountNumber();

    assertNotNull(accountNumber);

    entityManager.clear();

    AccountEntity result = accountRepository
        .findById(accountNumber)
        .orElseThrow(AssertionError::new);

    assertEquals(AccountType.S, result.getAccountType());

    assertEquals(
        new BigDecimal("0.00"),
        result.getAvailableBalance());

    assertEquals(
        customer.getCustomerNumber(),
        result.getCustomer().getCustomerNumber());
  }

  @Test
  void shouldSaveCheckingAccountSuccessfully() {

    AccountEntity account = createAccount(
        customer,
        AccountType.C,
        new BigDecimal("0.00"));

    AccountEntity savedAccount = accountRepository.saveAndFlush(account);

    Long accountNumber = savedAccount.getAccountNumber();

    assertNotNull(accountNumber);

    entityManager.clear();

    AccountEntity result = accountRepository
        .findById(accountNumber)
        .orElseThrow(AssertionError::new);

    assertEquals(AccountType.C, result.getAccountType());

    assertEquals(
        new BigDecimal("0.00"),
        result.getAvailableBalance());
  }

  @Test
  void shouldFindAccountsByCustomerNumber() {

    accountRepository.saveAndFlush(
        createAccount(
            customer,
            AccountType.S,
            new BigDecimal("0.00")));

    entityManager.clear();

    List<AccountEntity> accounts = accountRepository.findByCustomer_CustomerNumber(
        customer.getCustomerNumber());

    assertEquals(1, accounts.size());

    assertEquals(
        AccountType.S,
        accounts.get(0).getAccountType());
  }

  @Test
  void shouldFindMultipleAccountsForSameCustomer() {

    accountRepository.saveAndFlush(
        createAccount(
            customer,
            AccountType.S,
            new BigDecimal("0.00")));

    accountRepository.saveAndFlush(
        createAccount(
            customer,
            AccountType.C,
            new BigDecimal("0.00")));

    entityManager.clear();

    List<AccountEntity> accounts = accountRepository.findByCustomer_CustomerNumber(
        customer.getCustomerNumber());

    assertEquals(2, accounts.size());

    assertTrue(
        accounts.stream().anyMatch(
            account -> account.getAccountType() == AccountType.S));

    assertTrue(
        accounts.stream().anyMatch(
            account -> account.getAccountType() == AccountType.C));
  }

  @Test
  void shouldNotReturnAccountsBelongingToAnotherCustomer() {

    CustomerEntity anotherCustomer = createCustomer(
        "Maria Santos",
        "09987654321",
        "maria@example.com");

    accountRepository.saveAndFlush(
        createAccount(
            customer,
            AccountType.S,
            new BigDecimal("0.00")));

    accountRepository.saveAndFlush(
        createAccount(
            anotherCustomer,
            AccountType.C,
            new BigDecimal("0.00")));

    entityManager.clear();

    List<AccountEntity> accounts = accountRepository.findByCustomer_CustomerNumber(
        customer.getCustomerNumber());

    assertEquals(1, accounts.size());

    assertEquals(
        customer.getCustomerNumber(),
        accounts.get(0).getCustomer().getCustomerNumber());

    assertEquals(
        AccountType.S,
        accounts.get(0).getAccountType());
  }

  @Test
  void shouldReturnEmptyListWhenCustomerHasNoAccounts() {

    List<AccountEntity> accounts = accountRepository.findByCustomer_CustomerNumber(
        customer.getCustomerNumber());

    assertTrue(accounts.isEmpty());
  }

  @Test
  void shouldReturnEmptyListWhenCustomerDoesNotExist() {

    List<AccountEntity> accounts = accountRepository.findByCustomer_CustomerNumber(
        Long.MAX_VALUE);

    assertTrue(accounts.isEmpty());
  }

  @Test
  void shouldPreserveBalancePrecision() {

    BigDecimal balance = new BigDecimal("123456789.99");

    AccountEntity savedAccount = accountRepository.saveAndFlush(
        createAccount(
            customer,
            AccountType.S,
            balance));

    Long accountNumber = savedAccount.getAccountNumber();

    entityManager.clear();

    AccountEntity result = accountRepository
        .findById(accountNumber)
        .orElseThrow(AssertionError::new);

    assertEquals(balance, result.getAvailableBalance());
  }

  @Test
  void shouldRejectAccountWithoutCustomer() {

    AccountEntity account = createAccount(
        null,
        AccountType.S,
        new BigDecimal("0.00"));

    assertThrows(
        DataIntegrityViolationException.class,
        () -> accountRepository.saveAndFlush(account));
  }

  @Test
  void shouldRejectAccountWithoutAccountType() {

    AccountEntity account = createAccount(
        customer,
        null,
        new BigDecimal("0.00"));

    assertThrows(
        DataIntegrityViolationException.class,
        () -> accountRepository.saveAndFlush(account));
  }

  @Test
  void shouldRejectAccountWithoutBalance() {

    AccountEntity account = createAccount(
        customer,
        AccountType.S,
        null);

    assertThrows(
        DataIntegrityViolationException.class,
        () -> accountRepository.saveAndFlush(account));
  }

  private CustomerEntity createCustomer(
      String name,
      String mobile,
      String email) {

    CustomerEntity newCustomer = new CustomerEntity();

    newCustomer.setCustomerName(name);
    newCustomer.setCustomerMobile(mobile);
    newCustomer.setCustomerEmail(email);
    newCustomer.setAddress1("Pampanga");
    newCustomer.setAddress2("Philippines");

    return customerRepository.saveAndFlush(newCustomer);
  }

  private AccountEntity createAccount(
      CustomerEntity owner,
      AccountType accountType,
      BigDecimal balance) {

    AccountEntity account = new AccountEntity();

    account.setCustomer(owner);
    account.setAccountType(accountType);
    account.setAvailableBalance(balance);

    return account;
  }
}