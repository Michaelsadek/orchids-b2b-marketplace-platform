package com.teleport.marketplace.service;

import com.teleport.marketplace.entity.TransactionCap;
import com.teleport.marketplace.entity.User;
import com.teleport.marketplace.repository.TransactionCapRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@SuppressWarnings({"null"})
@Service
@RequiredArgsConstructor
public class TransactionCapService {
    
    private final TransactionCapRepository transactionCapRepository;
    
    @Transactional
    public void checkAndIncrementLimit(User user, BigDecimal amount) throws Exception {
        TransactionCap cap = transactionCapRepository.findByUserId(user.getId())
            .orElseGet(() -> createDefaultCap(user));
        
        resetTotalsIfNeeded(cap);
        
        if (cap.getCurrentDailyTotal().add(amount).compareTo(cap.getDailyLimit()) > 0) {
            throw new Exception("Daily transaction limit exceeded for user: " + user.getName());
        }
        
        if (cap.getCurrentMonthlyTotal().add(amount).compareTo(cap.getMonthlyLimit()) > 0) {
            throw new Exception("Monthly transaction limit exceeded for user: " + user.getName());
        }
        
        cap.setCurrentDailyTotal(cap.getCurrentDailyTotal().add(amount));
        cap.setCurrentMonthlyTotal(cap.getCurrentMonthlyTotal().add(amount));
        cap.setLastTransactionAt(LocalDateTime.now());
        transactionCapRepository.save(cap);
    }
    
    private TransactionCap createDefaultCap(User user) {
        TransactionCap cap = TransactionCap.builder()
            .user(user)
            .dailyLimit(new BigDecimal("10000.0000"))
            .monthlyLimit(new BigDecimal("50000.0000"))
            .currentDailyTotal(BigDecimal.ZERO)
            .currentMonthlyTotal(BigDecimal.ZERO)
            .build();
        return transactionCapRepository.save(cap);
    }
    
    private void resetTotalsIfNeeded(TransactionCap cap) {
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime last = cap.getLastTransactionAt();
        
        if (last == null) return;
        
        if (last.getDayOfYear() != now.getDayOfYear() || last.getYear() != now.getYear()) {
            cap.setCurrentDailyTotal(BigDecimal.ZERO);
        }
        
        if (last.getMonthValue() != now.getMonthValue() || last.getYear() != now.getYear()) {
            cap.setCurrentMonthlyTotal(BigDecimal.ZERO);
        }
    }
}
