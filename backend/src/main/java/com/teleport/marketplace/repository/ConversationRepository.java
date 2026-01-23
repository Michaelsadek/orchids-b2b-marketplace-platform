package com.teleport.marketplace.repository;

import com.teleport.marketplace.entity.Conversation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ConversationRepository extends JpaRepository<Conversation, Long> {
    
    @Query("SELECT c FROM Conversation c JOIN c.participants p WHERE p.id = :userId ORDER BY c.lastMessageAt DESC")
    List<Conversation> findByParticipantId(@Param("userId") Long userId);
    
    @Query("SELECT c FROM Conversation c JOIN c.participants p1 JOIN c.participants p2 " +
           "WHERE p1.id = :user1Id AND p2.id = :user2Id AND c.relatedTo = 'GENERAL'")
    Optional<Conversation> findDirectConversation(@Param("user1Id") Long user1Id, @Param("user2Id") Long user2Id);
    
    @Query("SELECT c FROM Conversation c WHERE c.relatedTo = :relatedTo AND c.relatedId = :relatedId")
    Optional<Conversation> findByRelatedToAndRelatedId(
        @Param("relatedTo") Conversation.RelatedToType relatedTo,
        @Param("relatedId") Long relatedId
    );
}
