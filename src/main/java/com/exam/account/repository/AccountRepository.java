package com.exam.account.repository;

import com.exam.account.entity.AccountEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface AccountRepository
    extends JpaRepository<AccountEntity, Long> {

  List<AccountEntity> findByCustomer_CustomerNumber(Long customerNumber);

}