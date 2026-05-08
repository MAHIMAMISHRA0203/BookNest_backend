package com.booknest.wallet.controller;

import com.booknest.wallet.dto.WalletDto;
import com.booknest.wallet.service.WalletService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/wallet")
@RequiredArgsConstructor
@Tag(name = "Wallet Service", description = "E-Wallet balance, top-up, deduction and statement APIs")
@SecurityRequirement(name = "bearerAuth")
public class WalletController {

    private final WalletService walletService;

    @PostMapping("/create/{userId}")
    @Operation(summary = "Create a new wallet for a user")
    public ResponseEntity<WalletDto.WalletResponse> createWallet(@PathVariable Long userId) {
        return new ResponseEntity<>(walletService.createWallet(userId), HttpStatus.CREATED);
    }

    @GetMapping("/{userId}")
    @Operation(summary = "Get wallet balance for a user")
    public ResponseEntity<WalletDto.WalletResponse> getWallet(@PathVariable Long userId) {
        return ResponseEntity.ok(walletService.getWalletByUser(userId));
    }

    @PostMapping("/{userId}/add-money")
    @Operation(summary = "Top-up wallet balance")
    public ResponseEntity<WalletDto.WalletResponse> addMoney(
            @PathVariable Long userId,
            @Valid @RequestBody WalletDto.AddMoneyRequest request) {
        return ResponseEntity.ok(walletService.addMoney(userId, request));
    }

    @PostMapping("/{userId}/deduct-money")
    @Operation(summary = "Deduct money from wallet for an order payment")
    public ResponseEntity<WalletDto.WalletResponse> deductMoney(
            @PathVariable Long userId,
            @Valid @RequestBody WalletDto.DeductMoneyRequest request) {
        return ResponseEntity.ok(walletService.deductMoney(userId, request));
    }

    @GetMapping("/{userId}/statements")
    @Operation(summary = "Get full transaction statement history")
    public ResponseEntity<List<WalletDto.StatementResponse>> getStatements(
            @PathVariable Long userId) {
        return ResponseEntity.ok(walletService.getStatements(userId));
    }

    @DeleteMapping("/{userId}")
    @Operation(summary = "Admin: Delete a wallet")
    public ResponseEntity<Map<String, String>> deleteWallet(@PathVariable Long userId) {
        walletService.deleteWallet(userId);
        return ResponseEntity.ok(Map.of("message", "Wallet deleted successfully"));
    }

    @GetMapping("/admin/all")
    @Operation(summary = "Admin: Get all wallets")
    public ResponseEntity<List<WalletDto.WalletResponse>> getAllWallets() {
        return ResponseEntity.ok(walletService.getAllWallets());
    }
}
