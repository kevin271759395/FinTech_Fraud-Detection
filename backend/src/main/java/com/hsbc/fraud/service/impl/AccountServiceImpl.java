package com.hsbc.fraud.service.impl;

import com.hsbc.fraud.model.Account;
import com.hsbc.fraud.repository.AccountRepository;
import com.hsbc.fraud.service.AccountService;
import com.hsbc.fraud.service.CacheService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Service;

@Service
public class AccountServiceImpl implements AccountService {

    @Autowired
    private AccountRepository accountRepository;

    @Autowired(required = false)
    private CacheService cacheService;

    @Override
    public Account getAccountInfo(String accountId) {
        // Try cache first if Redis is enabled
        if (cacheService != null) {
            Account cached = cacheService.getAccountInfo(accountId);
            if (cached != null) {
                return cached;
            }
        }

        // Fallback to database
        Account account = accountRepository.findByAccountId(accountId);
        
        // Cache the result if Redis is enabled
        if (account != null && cacheService != null) {
            cacheService.cacheAccountInfo(account.getAccountId(), account.getName(), account.getEmail());
        }
        
        return account;
    }

    @Override
    public Account saveAccount(Account account) {
        Account saved = accountRepository.save(account);
        
        // Update cache if Redis is enabled
        if (cacheService != null && saved.getAccountId() != null) {
            cacheService.cacheAccountInfo(saved.getAccountId(), saved.getName(), saved.getEmail());
        }
        
        return saved;
    }

    @Override
    public Account updateAccount(Account account) {
        Account updated = accountRepository.save(account);
        
        // Update cache if Redis is enabled
        if (cacheService != null && updated.getAccountId() != null) {
            cacheService.cacheAccountInfo(updated.getAccountId(), updated.getName(), updated.getEmail());
        }
        
        return updated;
    }
}