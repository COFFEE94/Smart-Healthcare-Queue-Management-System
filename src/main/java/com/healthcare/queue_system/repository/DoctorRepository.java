package com.healthcare.queue_system.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import com.healthcare.queue_system.model.Doctor;

@Repository
public interface DoctorRepository extends MongoRepository<Doctor, String> {
    List<Doctor> findByDepartment(String department);
    Optional<Doctor> findByUserId(String userId);
    Optional<Doctor> findByNameIgnoreCase(String name);
}