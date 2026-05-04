package com.healthcare.queue_system.repository;

import java.util.List;

import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import com.healthcare.queue_system.model.QueueHistory;

@Repository
public interface QueueHistoryRepository extends MongoRepository<QueueHistory, String> {
    List<QueueHistory> findByDoctorId(String doctorId);
}