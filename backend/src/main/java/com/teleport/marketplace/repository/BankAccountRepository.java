package com.teleport.marketplace.repository;

import com.teleport.marketplace.entity.BankAccount;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface BankAccountRepository extends JpaRepository<BankAccount, Long> {

    List<BankAccount> findByUserId(Long userId);

    List<BankAccount> findByCompanyId(Long companyId);

    Optional<BankAccount> findByPlaidAccountId(String plaidAccountId);

    Optional<BankAccount> findByStripeBankAccountId(String stripeBankAccountId);

    int countByUserId(Long userId);

    int countByCompanyId(Long companyId);

    boolean existsByUserIdAndVerificationStatus(Long userId, BankAccount.VerificationStatus status);

    boolean existsByCompanyIdAndVerificationStatus(Long companyId, BankAccount.VerificationStatus status);

    List<BankAccount> findByVerificationStatus(BankAccount.VerificationStatus status);
}
