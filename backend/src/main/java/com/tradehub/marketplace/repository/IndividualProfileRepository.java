package com.tradehub.marketplace.repository;

import com.tradehub.marketplace.entity.IndividualProfile;
import com.tradehub.marketplace.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface IndividualProfileRepository extends JpaRepository<IndividualProfile, Long> {
    Optional<IndividualProfile> findByUser(User user);
}
