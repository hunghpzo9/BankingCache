package com.banking.cache.service;

import com.banking.cache.model.AccountBalance;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

@Service
public class L1CacheService {
    /** L1 hit via Spring @Cacheable (Caffeine bean) */
    @Cacheable(value = "balances", key = "#accountId", unless = "#result == null")
    public AccountBalance getFromL1(String accountId) {
        return null;   // miss → Spring sẽ không cache null, fall-through L2
    }

    /** Populate L1 explicitly sau L2/DB hit */
    @org.springframework.cache.annotation.CachePut(value = "balances", key = "#accountId")
    public AccountBalance putToL1(String accountId, AccountBalance balance) {
        return balance;
    }

    @CacheEvict(value = "balances", key = "#accountId")
    public void evictL1(String accountId) { /* annotation does the work */ }
}
