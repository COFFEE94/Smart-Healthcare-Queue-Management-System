package com.healthcare.queue_system.model;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import lombok.Data;
import java.util.Date;

@Data
@Document(collection = "appointments")
public class Appointment {

    @Id
    private String id;
    private String patientId;
    private String doctorId;
    private int tokenNumber;
    private String status;
    private Date appointmentDate;
    private Date bookedAt;
}