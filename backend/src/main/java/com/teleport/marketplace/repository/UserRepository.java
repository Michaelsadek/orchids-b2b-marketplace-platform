package com.teleport.marketplace.repository;

import com.teleport.marketplace.entity.User;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findByEmail(String email);

    Optional<User> findByEmailHash(String emailHash);

    boolean existsByEmail(String email);

    boolean existsByEmailHash(String emailHash);

    // Support controller search methods
    List<User> findByNameContainingIgnoreCaseOrEmailContainingIgnoreCase(
            String name, String email, Pageable pageable);

    // Admin analytics
    long countByIsActiveTrue();

    long countByRole(com.teleport.marketplace.entity.Role role);
}
