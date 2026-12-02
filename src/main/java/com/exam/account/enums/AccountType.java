package com.exam.account.enums;

import lombok.Getter;
import lombok.AllArgsConstructor;

@Getter
@AllArgsConstructor
public enum AccountType {

  S("Savings"),
  C("Checking");

  private final String description;
}