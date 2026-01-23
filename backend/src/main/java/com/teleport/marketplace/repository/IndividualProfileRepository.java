package com.teleport.marketplace.repository;

import com.teleport.marketplace.entity.IndividualProfile;
import com.teleport.marketplace.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface IndividualProfileRepository extends JpaRepository<IndividualProfile, Long> {
    Optional<IndividualProfile> findByUser(User user);
}
