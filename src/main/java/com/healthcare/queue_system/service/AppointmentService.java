package com.healthcare.queue_system.service;

import java.util.Date;
import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.healthcare.queue_system.model.Appointment;
import com.healthcare.queue_system.model.QueueHistory;
import com.healthcare.queue_system.model.User;
import com.healthcare.queue_system.repository.AppointmentRepository;
import com.healthcare.queue_system.repository.QueueHistoryRepository;
import com.healthcare.queue_system.repository.UserRepository;

@Service
public class AppointmentService {

    @Autowired
    private AppointmentRepository appointmentRepository;

    @Autowired
    private QueueHistoryRepository queueHistoryRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private SmsService smsService;

    public Appointment bookAppointment(Appointment appointment) {

        List<Appointment> allAppointments = appointmentRepository
            .findByDoctorId(appointment.getDoctorId());

        appointment.setTokenNumber(allAppointments.size() + 1);
        appointment.setStatus("waiting");
        appointment.setBookedAt(new Date());

        Appointment saved = appointmentRepository.save(appointment);

        new Thread(() -> {
            try {
                System.out.println("=== SMS DEBUG ===");
                System.out.println("PatientId: " + appointment.getPatientId());

                List<User> allUsers = userRepository.findAll();
                System.out.println("Total users in DB: " + allUsers.size());

                Optional<User> patient = userRepository
                    .findById(appointment.getPatientId());

                System.out.println("Patient found: " + patient.isPresent());

                if (patient.isPresent()) {
                    System.out.println("Patient name: " + patient.get().getName());
                    System.out.println("Patient phone: " + patient.get().getPhone());

                    String phone = patient.get().getPhone();
                    if (phone != null && !phone.isEmpty()) {
                        String fullPhone = "+91" + phone.trim();
                        System.out.println("Sending to: " + fullPhone);
                        String msg = "MediQueue: Appointment confirmed! Token #"
                            + saved.getTokenNumber()
                            + ". Please arrive on time!";
                        smsService.sendSms(fullPhone, msg);
                    } else {
                        System.out.println("ERROR: Phone is null or empty!");
                    }
                } else {
                    System.out.println("ERROR: Patient not found with id: "
                        + appointment.getPatientId());
                }
            } catch (Exception e) {
                System.out.println("SMS ERROR: " + e.getMessage());
                e.printStackTrace();
            }
        }).start();

        return saved;
    }

    public List<Appointment> getAppointmentsByDoctor(String doctorId) {
        return appointmentRepository.findByDoctorId(doctorId);
    }

    public List<Appointment> getAppointmentsByPatient(String patientId) {
        return appointmentRepository.findByPatientId(patientId);
    }

    public List<Appointment> getWaitingByDoctor(String doctorId) {
        return appointmentRepository
            .findByDoctorIdAndStatus(doctorId, "waiting");
    }

    public Optional<Appointment> getAppointmentById(String id) {
        return appointmentRepository.findById(id);
    }

    public Appointment updateStatus(String id, String status) {
        Optional<Appointment> existing = appointmentRepository.findById(id);
        if (existing.isPresent()) {
            Appointment appointment = existing.get();
            appointment.setStatus(status);
            Appointment updated = appointmentRepository.save(appointment);

            new Thread(() -> {
                try {
                    Optional<User> patient = userRepository
                        .findById(appointment.getPatientId());

                    if (patient.isPresent()) {
                        String phone = patient.get().getPhone();
                        if (phone != null && !phone.isEmpty()) {
                            String fullPhone = "+91" + phone.trim();

                            if (status.equals("in-progress")) {
                                String msg = "MediQueue: It's your turn! Token #"
                                    + appointment.getTokenNumber()
                                    + " — Please proceed to the doctor's room now.";
                                smsService.sendSms(fullPhone, msg);
                                System.out.println("Turn SMS sent to: " + fullPhone);
                            }

                            if (status.equals("done")) {
                                String msg = "MediQueue: Appointment complete. "
                                    + "Thank you for visiting. Get well soon!";
                                smsService.sendSms(fullPhone, msg);
                                System.out.println("Done SMS sent to: " + fullPhone);
                            }

                            if (status.equals("cancelled")) {
                                String msg = "MediQueue: Your appointment has been "
                                    + "cancelled. Please rebook if needed.";
                                smsService.sendSms(fullPhone, msg);
                                System.out.println("Cancel SMS sent to: " + fullPhone);
                            }
                        }
                    }
                } catch (Exception e) {
                    System.out.println("SMS ERROR: " + e.getMessage());
                }
            }).start();

            return updated;
        }
        return null;
    }

    public int predictWaitTime(String doctorId) {
        List<QueueHistory> history = queueHistoryRepository
            .findByDoctorId(doctorId);
        if (history.isEmpty()) return 10;
        int total = 0;
        for (QueueHistory q : history) {
            total += q.getAvgConsultationMinutes();
        }
        int avgMinutes = total / history.size();
        List<Appointment> waiting = appointmentRepository
            .findByDoctorIdAndStatus(doctorId, "waiting");
        return avgMinutes * waiting.size();
    }
}