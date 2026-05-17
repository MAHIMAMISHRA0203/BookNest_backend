package com.booknest.wallet.service;

import com.booknest.wallet.dto.WalletDto;
import com.booknest.wallet.entity.Statement;
import com.booknest.wallet.entity.Wallet;
import com.booknest.wallet.exception.BookNestException;
import com.booknest.wallet.repository.StatementRepository;
import com.booknest.wallet.repository.WalletRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class WalletServiceImplTest {

    @Mock
    private WalletRepository walletRepository;
    @Mock
    private StatementRepository statementRepository;

    @InjectMocks
    private WalletServiceImpl walletService;

    @Test
    void createWalletThrowsWhenExists() {
        when(walletRepository.existsByUserId(1L)).thenReturn(true);
        assertThrows(BookNestException.class, () -> walletService.createWallet(1L));
    }

    @Test
    void addMoneyAndDeductMoneyUpdateBalance() {
        Wallet wallet = Wallet.builder().walletId(2L).userId(2L).currentBalance(100.0).build();
        when(walletRepository.findByUserId(2L)).thenReturn(Optional.of(wallet));
        when(walletRepository.save(wallet)).thenReturn(wallet);

        WalletDto.WalletResponse added = walletService.addMoney(2L, new WalletDto.AddMoneyRequest(50.0, null));
        assertEquals(150.0, added.getCurrentBalance());

        WalletDto.WalletResponse deducted = walletService.deductMoney(2L, new WalletDto.DeductMoneyRequest(40.0, 99L, null));
        assertEquals(110.0, deducted.getCurrentBalance());
    }

    @Test
    void deductMoneyThrowsWhenInsufficient() {
        Wallet wallet = Wallet.builder().walletId(3L).userId(3L).currentBalance(10.0).build();
        when(walletRepository.findByUserId(3L)).thenReturn(Optional.of(wallet));
        assertThrows(BookNestException.class,
                () -> walletService.deductMoney(3L, new WalletDto.DeductMoneyRequest(20.0, null, null)));
    }

    @Test
    void getStatementsMapsResponse() {
        Wallet wallet = Wallet.builder().walletId(4L).userId(4L).build();
        Statement s = Statement.builder()
                .statementId(1L)
                .transactionType(Statement.TransactionType.DEPOSIT)
                .amount(10.0)
                .transactionRemarks("r")
                .wallet(wallet)
                .build();
        when(walletRepository.findByUserId(4L)).thenReturn(Optional.of(wallet));
        when(statementRepository.findByWalletWalletId(4L)).thenReturn(List.of(s));

        List<WalletDto.StatementResponse> list = walletService.getStatements(4L);
        assertEquals(1, list.size());
        assertEquals("DEPOSIT", list.get(0).getTransactionType());
    }
}
