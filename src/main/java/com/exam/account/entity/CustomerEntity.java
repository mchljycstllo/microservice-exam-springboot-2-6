package com.exam.account.entity;

import javax.persistence.*;

import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "customers", uniqueConstraints = {
    @UniqueConstraint(name = "uk_customers_mobile", columnNames = "customer_mobile"),
    @UniqueConstraint(name = "uk_customers_email", columnNames = "customer_email")
})
@Getter
@Setter
@NoArgsConstructor
public class CustomerEntity {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  @Column(name = "customer_number")
  private Long customerNumber;

  @Column(name = "customer_name", nullable = false, length = 50)
  private String customerName;

  @Column(name = "customer_mobile", nullable = false, length = 20)
  private String customerMobile;

  @Column(name = "customer_email", nullable = false, length = 50)
  private String customerEmail;

  @Column(name = "address1", nullable = false, length = 100)
  private String address1;

  @Column(name = "address2", length = 100)
  private String address2;
}