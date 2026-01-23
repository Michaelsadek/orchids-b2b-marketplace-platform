package com.teleport.marketplace.repository;

import com.teleport.marketplace.entity.FraudFlag;
import com.teleport.marketplace.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface FraudFlagRepository extends JpaRepository<FraudFlag, Long> {
    List<FraudFlag> findAllByUser(User user);
    List<FraudFlag> findAllByIsResolvedFalse();
}
