package com.tradehub.marketplace.repository;

import com.tradehub.marketplace.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findByEmail(String email);

    Optional<User> findByEmailHash(String emailHash);

    boolean existsByEmail(String email);

    boolean existsByEmailHash(String emailHash);
}
