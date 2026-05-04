package com.healthcare.queue_system.model;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import lombok.Data;

@Data
@Document(collection = "doctors")
public class Doctor {

    @Id
    private String id;
    private String userId;
    private String name;
    private String department;
    private String qualification;
    private String availableFrom;
    private String availableTo;
}