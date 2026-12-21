package com.saludvital.dao;

import com.saludvital.model.Appointment;
import com.saludvital.model.AppointmentStatus;
import com.saludvital.model.PrescriptionItem;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

// Contrato para agendar citas, reagendar, cancelar, registrar llegada y asignar turnos sin cita
public interface AppointmentDAO {

    List<Appointment> findAll();

    Appointment findById(int id);

    List<Appointment> findByDate(LocalDate date);

    List<Appointment> findByPatient(int patientId);

    List<Appointment> findActiveByPatient(int patientId);

    List<Appointment> findByDoctorAndDate(int doctorId, LocalDate date);

    List<Appointment> findByStatus(AppointmentStatus status);

    Appointment save(Appointment appointment);

    void update(Appointment appointment);

    void updateStatus(int appointmentId, AppointmentStatus newStatus);

    void registerArrival(int appointmentId, LocalDateTime arrivalTime);

    List<PrescriptionItem> findPrescriptionItems(int appointmentId);

    void savePrescriptionItems(int appointmentId, List<PrescriptionItem> items);
}
