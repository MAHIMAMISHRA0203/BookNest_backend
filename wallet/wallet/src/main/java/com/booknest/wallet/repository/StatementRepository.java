package com.booknest.wallet.repository;

import com.booknest.wallet.entity.Statement;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface StatementRepository extends JpaRepository<Statement, Long> {
    List<Statement> findByWalletWalletId(Long walletId);
    List<Statement> findByWalletUserId(Long userId);
    List<Statement> findByTransactionType(Statement.TransactionType type);
    List<Statement> findByOrderId(Long orderId);
}
