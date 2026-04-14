package com.raynx.account.service;

import com.raynx.account.entity.Account;

public interface AccountingService {

    void transfer(Account fromAccount,
                  Account toAccount,
                  Double amount,
                  String description);
}