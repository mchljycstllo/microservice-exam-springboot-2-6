package com.exam.account.entity;

import javax.persistence.*;
import java.math.BigDecimal;

import com.exam.account.enums.AccountType;

import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "accounts", indexes = {
    @Index(name = "idx_accounts_customer_number", columnList = "customer_number")
})
@Getter
@Setter
@NoArgsConstructor
public class AccountEntity {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  @Column(name = "account_number")
  private Long accountNumber;

  @ManyToOne(fetch = FetchType.LAZY, optional = false)
  @JoinColumn(name = "customer_number", nullable = false)
  private CustomerEntity customer;

  @Enumerated(EnumType.STRING)
  @Column(name = "account_type", nullable = false, length = 1)
  private AccountType accountType;

  @Column(name = "available_balance", nullable = false, precision = 19, scale = 2)
  private BigDecimal availableBalance;
}