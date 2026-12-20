package com.saludvital.dao;

import com.saludvital.model.Doctor;
import com.saludvital.model.DoctorScheduleSlot;
import java.time.LocalDate;
import java.util.List;

// Contrato para listar médicos por especialidad y verificar horarios disponibles
public interface DoctorDAO {

    List<Doctor> findAll();

    Doctor findById(int id);

    List<Doctor> findBySpecialty(int specialtyId);

    List<Doctor> findAvailableDoctors(int specialtyId, LocalDate date);

    List<DoctorScheduleSlot> findAvailableSlots(int doctorId, LocalDate date);

    List<DoctorScheduleSlot> findAvailableSlotsBySpecialty(int specialtyId, LocalDate date);

    DoctorScheduleSlot findSlotById(int slotId);

    void markSlotAvailability(int slotId, boolean available);

    Doctor save(Doctor doctor);

    void update(Doctor doctor);
}
