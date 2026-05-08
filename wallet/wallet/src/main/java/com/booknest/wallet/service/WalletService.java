package com.booknest.wallet.service;

import com.booknest.wallet.dto.WalletDto;
import java.util.List;

public interface WalletService {
    WalletDto.WalletResponse createWallet(Long userId);
    WalletDto.WalletResponse getWalletByUser(Long userId);
    WalletDto.WalletResponse addMoney(Long userId, WalletDto.AddMoneyRequest request);
    WalletDto.WalletResponse deductMoney(Long userId, WalletDto.DeductMoneyRequest request);
    List<WalletDto.StatementResponse> getStatements(Long userId);
    void deleteWallet(Long userId);
    List<WalletDto.WalletResponse> getAllWallets();
}
