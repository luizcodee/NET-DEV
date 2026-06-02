package com.example.proxnet.repository.jpa;

import com.example.proxnet.domain.connection.Connection;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;

public interface ConnectionRepository extends JpaRepository<Connection, Long> {

    List<Connection> findByReceiverIdAndStatus(Long receiverId, String status);

    List<Connection> findByRequesterIdAndStatus(Long requesterId, String status);

    @Query("SELECT c FROM Connection c WHERE (c.requesterId = :uid OR c.receiverId = :uid) AND c.status = 'ACCEPTED'")
    List<Connection> findAcceptedByUserId(@Param("uid") Long userId);
}