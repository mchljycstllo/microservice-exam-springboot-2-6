package com.exam.account.repository;

import java.util.Optional;

import com.exam.account.entity.CustomerEntity;

import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.dao.DataIntegrityViolationException;

import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest
class CustomerRepositoryTest {

  @Autowired
  private CustomerRepository customerRepository;

  @Test
  void shouldSaveCustomerSuccessfully() {

    CustomerEntity customer = createCustomer(
        "09123456789",
        "juan@example.com");

    CustomerEntity savedCustomer = customerRepository.saveAndFlush(customer);

    assertNotNull(savedCustomer.getCustomerNumber());
    assertEquals("Juan Dela Cruz", savedCustomer.getCustomerName());
    assertEquals("09123456789", savedCustomer.getCustomerMobile());
    assertEquals("juan@example.com", savedCustomer.getCustomerEmail());
    assertEquals("San Fernando, Pampanga", savedCustomer.getAddress1());
    assertEquals("Philippines", savedCustomer.getAddress2());
  }

  @Test
  void shouldFindCustomerByCustomerNumber() {

    CustomerEntity customer = createCustomer(
        "09123456789",
        "juan@example.com");

    CustomerEntity savedCustomer = customerRepository.saveAndFlush(customer);

    Optional<CustomerEntity> result = customerRepository.findById(
        savedCustomer.getCustomerNumber());

    assertTrue(result.isPresent());

    assertEquals(
        savedCustomer.getCustomerNumber(),
        result.get().getCustomerNumber());

    assertEquals(
        "Juan Dela Cruz",
        result.get().getCustomerName());
  }

  @Test
  void shouldReturnEmptyWhenCustomerDoesNotExist() {

    Optional<CustomerEntity> result = customerRepository.findById(Long.MAX_VALUE);

    assertFalse(result.isPresent());
  }

  @Test
  void shouldReturnTrueWhenMobileExists() {

    customerRepository.saveAndFlush(
        createCustomer(
            "09123456789",
            "juan@example.com"));

    assertTrue(
        customerRepository.existsByCustomerMobile(
            "09123456789"));
  }

  @Test
  void shouldReturnFalseWhenMobileDoesNotExist() {

    assertFalse(
        customerRepository.existsByCustomerMobile(
            "09999999999"));
  }

  @Test
  void shouldReturnTrueWhenEmailExists() {

    customerRepository.saveAndFlush(
        createCustomer(
            "09123456789",
            "juan@example.com"));

    assertTrue(
        customerRepository.existsByCustomerEmail(
            "juan@example.com"));
  }

  @Test
  void shouldReturnFalseWhenEmailDoesNotExist() {

    assertFalse(
        customerRepository.existsByCustomerEmail(
            "unknown@example.com"));
  }

  @Test
  void shouldRejectDuplicateMobileNumber() {

    customerRepository.saveAndFlush(
        createCustomer(
            "09123456789",
            "juan@example.com"));

    CustomerEntity duplicateCustomer = createCustomer(
        "09123456789",
        "pedro@example.com");

    assertThrows(
        DataIntegrityViolationException.class,
        () -> customerRepository.saveAndFlush(
            duplicateCustomer));
  }

  @Test
  void shouldRejectDuplicateEmail() {

    customerRepository.saveAndFlush(
        createCustomer(
            "09123456789",
            "juan@example.com"));

    CustomerEntity duplicateCustomer = createCustomer(
        "09987654321",
        "juan@example.com");

    assertThrows(
        DataIntegrityViolationException.class,
        () -> customerRepository.saveAndFlush(
            duplicateCustomer));
  }

  @Test
  void shouldSaveCustomerWithoutOptionalAddress() {

    CustomerEntity customer = createCustomer(
        "09123456789",
        "juan@example.com");

    customer.setAddress2(null);

    CustomerEntity savedCustomer = customerRepository.saveAndFlush(customer);

    assertNotNull(savedCustomer.getCustomerNumber());
    assertNull(savedCustomer.getAddress2());
  }

  private CustomerEntity createCustomer(
      String mobile,
      String email) {

    CustomerEntity customer = new CustomerEntity();

    customer.setCustomerName("Juan Dela Cruz");
    customer.setCustomerMobile(mobile);
    customer.setCustomerEmail(email);
    customer.setAddress1("San Fernando, Pampanga");
    customer.setAddress2("Philippines");

    return customer;
  }
}