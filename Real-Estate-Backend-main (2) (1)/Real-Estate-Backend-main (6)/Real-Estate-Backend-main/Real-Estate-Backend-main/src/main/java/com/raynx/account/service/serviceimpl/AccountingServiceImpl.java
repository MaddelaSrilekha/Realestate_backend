package com.raynx.account.service.serviceimpl;

import com.raynx.account.entity.Account;
import com.raynx.account.service.AccountingService;
import com.raynx.common.enums.LedgerType;
import com.raynx.escrow.entity.LedgerEntry;
import com.raynx.escrow.repository.LedgerRepository;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AccountingServiceImpl implements AccountingService {

    private final LedgerRepository ledgerRepository;

    @Override
    @Transactional
    public void transfer(Account fromAccount,
                         Account toAccount,
                         Double amount,
                         String description) {

        // DEBIT entry
        ledgerRepository.save(
                LedgerEntry.builder()
                        .amount(amount)
                        .type(LedgerType.DEBIT)
                        .description(description)
                        .build()
        );

        // CREDIT entry
        ledgerRepository.save(
                LedgerEntry.builder()
                        .amount(amount)
                        .type(LedgerType.CREDIT)
                        .description(description)
                        .build()
        );
    }
}