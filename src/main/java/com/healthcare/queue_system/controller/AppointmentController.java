package com.healthcare.queue_system.controller;

import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.healthcare.queue_system.model.Appointment;
import com.healthcare.queue_system.repository.AppointmentRepository;

@RestController
@RequestMapping("/api/appointments")
@CrossOrigin(origins = "*")
public class AppointmentController {

    @Autowired
    private AppointmentRepository appointmentRepository;

    @PostMapping("/book")
    public ResponseEntity<Appointment> bookAppointment(@RequestBody Appointment appointment) {
        Appointment saved = appointmentRepository.save(appointment);
        return ResponseEntity.ok(saved);
    }

    @GetMapping("/doctor/{doctorId}")
    public ResponseEntity<List<Appointment>> getByDoctor(@PathVariable String doctorId) {
        return ResponseEntity.ok(appointmentRepository.findByDoctorId(doctorId));
    }

    @GetMapping("/patient/{patientId}")
    public ResponseEntity<List<Appointment>> getByPatient(@PathVariable String patientId) {
        return ResponseEntity.ok(appointmentRepository.findByPatientId(patientId));
    }

    @GetMapping("/waiting/{doctorId}")
    public ResponseEntity<List<Appointment>> getWaiting(@PathVariable String doctorId) {
        return ResponseEntity.ok(appointmentRepository.findByDoctorIdAndStatus(doctorId, "WAITING"));
    }

    @PutMapping("/status/{id}")
    public ResponseEntity<Appointment> updateStatus(
            @PathVariable String id,
            @RequestParam String status) {
        Optional<Appointment> appointmentOpt = appointmentRepository.findById(id);
        if (appointmentOpt.isPresent()) {
            Appointment updated = appointmentOpt.get();
            updated.setStatus(status);
            return ResponseEntity.ok(appointmentRepository.save(updated));
        }
        return ResponseEntity.notFound().build();
    }

    @GetMapping("/waittime/{doctorId}")
    public ResponseEntity<Integer> getWaitTime(@PathVariable String doctorId) {
        List<Appointment> expected = appointmentRepository.findByDoctorIdAndStatus(doctorId, "WAITING");
        return ResponseEntity.ok(expected.size() * 15);
    }
}