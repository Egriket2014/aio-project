package org.example.producer.repository;

import org.example.producer.entity.MessageRequest;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface MessageRequestRepository extends JpaRepository<MessageRequest, UUID> {
}
