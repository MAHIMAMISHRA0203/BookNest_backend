package com.booknest.wallet.service;


import com.booknest.wallet.dto.WalletDto;
import com.booknest.wallet.entity.Statement;
import com.booknest.wallet.entity.Wallet;
import com.booknest.wallet.exception.BookNestException;
import com.booknest.wallet.repository.StatementRepository;
import com.booknest.wallet.repository.WalletRepository;
import com.booknest.wallet.service.WalletService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class WalletServiceImpl implements WalletService {

    private final WalletRepository walletRepository;
    private final StatementRepository statementRepository;

    @Override
    @Transactional
    public WalletDto.WalletResponse createWallet(Long userId) {
        if (walletRepository.existsByUserId(userId)) {
            throw new BookNestException("Wallet already exists for user: " + userId);
        }
        Wallet wallet = Wallet.builder()
                .userId(userId)
                .currentBalance(0.0)
                .build();
        return mapToResponse(walletRepository.save(wallet));
    }

    @Override
    public WalletDto.WalletResponse getWalletByUser(Long userId) {
        return mapToResponse(findWalletOrThrow(userId));
    }

    @Override
    @Transactional
    public WalletDto.WalletResponse addMoney(Long userId, WalletDto.AddMoneyRequest request) {
        Wallet wallet = findWalletOrThrow(userId);
        wallet.setCurrentBalance(wallet.getCurrentBalance() + request.getAmount());

        Statement statement = Statement.builder()
                .transactionType(Statement.TransactionType.DEPOSIT)
                .amount(request.getAmount())
                .transactionRemarks(request.getRemarks() != null
                        ? request.getRemarks() : "Wallet top-up")
                .wallet(wallet)
                .build();

        wallet.getStatements().add(statement);
        return mapToResponse(walletRepository.save(wallet));
    }

    @Override
    @Transactional
    public WalletDto.WalletResponse deductMoney(Long userId, WalletDto.DeductMoneyRequest request) {
        Wallet wallet = findWalletOrThrow(userId);

        if (wallet.getCurrentBalance() < request.getAmount()) {
            throw new BookNestException("Insufficient wallet balance. Available: "
                    + wallet.getCurrentBalance());
        }

        wallet.setCurrentBalance(wallet.getCurrentBalance() - request.getAmount());

        Statement statement = Statement.builder()
                .transactionType(Statement.TransactionType.WITHDRAWAL)
                .amount(request.getAmount())
                .orderId(request.getOrderId())
                .transactionRemarks(request.getRemarks() != null
                        ? request.getRemarks() : "Order payment")
                .wallet(wallet)
                .build();

        wallet.getStatements().add(statement);
        return mapToResponse(walletRepository.save(wallet));
    }

    @Override
    public List<WalletDto.StatementResponse> getStatements(Long userId) {
        Wallet wallet = findWalletOrThrow(userId);
        return statementRepository.findByWalletWalletId(wallet.getWalletId())
                .stream().map(this::mapStatementToResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public void deleteWallet(Long userId) {
        Wallet wallet = findWalletOrThrow(userId);
        walletRepository.delete(wallet);
    }

    @Override
    public List<WalletDto.WalletResponse> getAllWallets() {
        return walletRepository.findAll()
                .stream().map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    private Wallet findWalletOrThrow(Long userId) {
        return walletRepository.findByUserId(userId)
                .orElseThrow(() -> new BookNestException(
                        "Wallet not found for user: " + userId));
    }

    private WalletDto.WalletResponse mapToResponse(Wallet wallet) {
        return WalletDto.WalletResponse.builder()
                .walletId(wallet.getWalletId())
                .userId(wallet.getUserId())
                .currentBalance(wallet.getCurrentBalance())
                .build();
    }

    private WalletDto.StatementResponse mapStatementToResponse(Statement s) {
        return WalletDto.StatementResponse.builder()
                .statementId(s.getStatementId())
                .transactionType(s.getTransactionType().name())
                .amount(s.getAmount())
                .dateTime(s.getDateTime())
                .orderId(s.getOrderId())
                .transactionRemarks(s.getTransactionRemarks())
                .build();
    }
}