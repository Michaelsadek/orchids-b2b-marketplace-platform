package com.teleport.marketplace.repository;

import com.teleport.marketplace.entity.DisputeFile;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface DisputeFileRepository extends JpaRepository<DisputeFile, Long> {
    
    List<DisputeFile> findByDisputeId(Long disputeId);
    
    List<DisputeFile> findByUploadedById(Long userId);
}
