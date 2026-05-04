package com.healthcare.queue_system.model;

import java.util.Date;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import lombok.Data;

@Data
@Document(collection = "notifications")
public class Notification {

    @Id
    private String id;
    private String appointmentId;
    private String type;
    private String message;
    private String status;
    private Date sentAt;
}