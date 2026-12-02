package com.exam.account.controller;

import javax.validation.Valid;

import com.exam.account.dto.AccountCreationRequestDto;
import com.exam.account.dto.AccountCreationResponseDto;
import com.exam.account.dto.AccountInquiryResponseDto;
import com.exam.account.service.AccountService;

import lombok.RequiredArgsConstructor;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/account")
@RequiredArgsConstructor
public class AccountController {

  private final AccountService accountService;

  @PostMapping
  public ResponseEntity<AccountCreationResponseDto> createAccount(
      @Valid @RequestBody AccountCreationRequestDto request) {

    AccountCreationResponseDto response = accountService.createAccount(request);

    return ResponseEntity
        .status(HttpStatus.CREATED)
        .body(response);
  }

  @GetMapping("/{customerNumber}")
  public ResponseEntity<AccountInquiryResponseDto> inquireAccount(
      @PathVariable("customerNumber") Long customerNumber) {

    AccountInquiryResponseDto response = accountService.inquireAccount(customerNumber);

    return ResponseEntity
        .status(HttpStatus.FOUND)
        .body(response);
  }
}