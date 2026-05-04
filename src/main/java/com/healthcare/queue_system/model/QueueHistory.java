package com.healthcare.queue_system.model;

import java.util.Date;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import lombok.Data;

@Data
@Document(collection = "queue_history")
public class QueueHistory {

    @Id
    private String id;
    private String doctorId;
    private Date appointmentDate;
    private int avgConsultationMinutes;
    private int totalPatients;
    private Date recordedAt;
}