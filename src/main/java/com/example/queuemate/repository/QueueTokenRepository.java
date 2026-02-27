package com.example.queuemate.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import com.example.queuemate.entity.QueueToken;

public interface QueueTokenRepository extends JpaRepository<QueueToken, Long> {

    QueueToken findFirstByStatusOrderByTokenNumberAsc(String status);
}