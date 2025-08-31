package com.hsbc.fraud.service;

import com.hsbc.fraud.model.Account;

public interface AccountService {
    Account getAccountInfo(String accountId);
    Account saveAccount(Account account);
    Account updateAccount(Account account);
}