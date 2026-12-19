package com.saludvital.dao.mock;

import com.saludvital.dao.DoctorDAO;
import com.saludvital.model.Doctor;
import com.saludvital.model.DoctorScheduleSlot;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

// Implementación mock en memoria de DoctorDAO
public class MockDoctorDAO implements DoctorDAO {

    private final MockDataStore store;

    public MockDoctorDAO() {
        this.store = MockDataStore.getInstance();
    }

    @Override
    public List<Doctor> findAll() {
        return new ArrayList<Doctor>(store.getDoctors());
    }

    @Override
    public Doctor findById(int id) {
        List<Doctor> doctors = store.getDoctors();
        for (int i = 0; i < doctors.size(); i++) {
            if (doctors.get(i).getId() == id) {
                return doctors.get(i);
            }
        }
        return null;
    }

    @Override
    public List<Doctor> findBySpecialty(int specialtyId) {
        List<Doctor> result = new ArrayList<Doctor>();
        List<Doctor> doctors = store.getDoctors();
        for (int i = 0; i < doctors.size(); i++) {
            if (doctors.get(i).getSpecialtyId() == specialtyId) {
                result.add(doctors.get(i));
            }
        }
        return result;
    }

    @Override
    public List<Doctor> findAvailableDoctors(int specialtyId, LocalDate date) {
        List<Doctor> result = new ArrayList<Doctor>();
        List<Doctor> bySpecialty = findBySpecialty(specialtyId);
        for (int i = 0; i < bySpecialty.size(); i++) {
            Doctor doc = bySpecialty.get(i);
            if (doc.isAvailable() && !findAvailableSlots(doc.getId(), date).isEmpty()) {
                result.add(doc);
            }
        }
        return result;
    }

    @Override
    public List<DoctorScheduleSlot> findAvailableSlots(int doctorId, LocalDate date) {
        List<DoctorScheduleSlot> result = new ArrayList<DoctorScheduleSlot>();
        List<DoctorScheduleSlot> slots = store.getScheduleSlots();
        for (int i = 0; i < slots.size(); i++) {
            DoctorScheduleSlot slot = slots.get(i);
            if (slot.isAvailable() && slot.getDoctorId() == doctorId && slot.getDate().equals(date)) {
                result.add(slot);
            }
        }
        return result;
    }

    @Override
    public List<DoctorScheduleSlot> findAvailableSlotsBySpecialty(int specialtyId, LocalDate date) {
        List<DoctorScheduleSlot> result = new ArrayList<DoctorScheduleSlot>();
        List<DoctorScheduleSlot> slots = store.getScheduleSlots();
        for (int i = 0; i < slots.size(); i++) {
            DoctorScheduleSlot slot = slots.get(i);
            if (slot.isAvailable() && slot.getSpecialtyId() == specialtyId && slot.getDate().equals(date)) {
                result.add(slot);
            }
        }
        return result;
    }

    @Override
    public DoctorScheduleSlot findSlotById(int slotId) {
        List<DoctorScheduleSlot> slots = store.getScheduleSlots();
        for (int i = 0; i < slots.size(); i++) {
            if (slots.get(i).getId() == slotId) {
                return slots.get(i);
            }
        }
        return null;
    }

    @Override
    public void markSlotAvailability(int slotId, boolean available) {
        DoctorScheduleSlot slot = findSlotById(slotId);
        if (slot != null) {
            slot.setAvailable(available);
        }
    }

    @Override
    public Doctor save(Doctor doctor) {
        doctor.setId(store.nextDoctorId());
        store.getDoctors().add(doctor);
        store.generateScheduleSlotsForDoctor(doctor);
        return doctor;
    }

    @Override
    public void update(Doctor doctor) {
        List<Doctor> doctors = store.getDoctors();
        for (int i = 0; i < doctors.size(); i++) {
            if (doctors.get(i).getId() == doctor.getId()) {
                doctors.set(i, doctor);
                break;
            }
        }
        List<DoctorScheduleSlot> slots = store.getScheduleSlots();
        for (int i = 0; i < slots.size(); i++) {
            DoctorScheduleSlot slot = slots.get(i);
            if (slot.getDoctorId() == doctor.getId()) {
                slot.setDoctorName(doctor.getName());
            }
        }
    }
}
