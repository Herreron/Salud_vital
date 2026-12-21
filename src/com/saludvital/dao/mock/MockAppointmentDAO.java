package com.saludvital.dao.mock;

import com.saludvital.dao.AppointmentDAO;
import com.saludvital.model.Appointment;
import com.saludvital.model.AppointmentStatus;
import com.saludvital.model.PrescriptionItem;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

// Implementación mock en memoria de AppointmentDAO
public class MockAppointmentDAO implements AppointmentDAO {

    private final MockDataStore store;

    public MockAppointmentDAO() {
        this.store = MockDataStore.getInstance();
    }

    @Override
    public List<Appointment> findAll() {
        return new ArrayList<Appointment>(store.getAppointments());
    }

    @Override
    public Appointment findById(int id) {
        List<Appointment> list = store.getAppointments();
        for (int i = 0; i < list.size(); i++) {
            if (list.get(i).getId() == id) {
                return list.get(i);
            }
        }
        return null;
    }

    @Override
    public List<Appointment> findByDate(LocalDate date) {
        List<Appointment> result = new ArrayList<Appointment>();
        List<Appointment> list = store.getAppointments();
        for (int i = 0; i < list.size(); i++) {
            Appointment a = list.get(i);
            if (a.getDate() != null && a.getDate().equals(date)) {
                result.add(a);
            }
        }
        return result;
    }

    @Override
    public List<Appointment> findByPatient(int patientId) {
        List<Appointment> result = new ArrayList<Appointment>();
        List<Appointment> list = store.getAppointments();
        for (int i = 0; i < list.size(); i++) {
            if (list.get(i).getPatientId() == patientId) {
                result.add(list.get(i));
            }
        }
        return result;
    }

    @Override
    public List<Appointment> findActiveByPatient(int patientId) {
        List<Appointment> result = new ArrayList<Appointment>();
        List<Appointment> list = store.getAppointments();
        for (int i = 0; i < list.size(); i++) {
            Appointment a = list.get(i);
            if (a.getPatientId() == patientId && a.getStatus() == AppointmentStatus.PROGRAMADA) {
                result.add(a);
            }
        }
        return result;
    }

    @Override
    public List<Appointment> findByDoctorAndDate(int doctorId, LocalDate date) {
        List<Appointment> result = new ArrayList<Appointment>();
        List<Appointment> list = store.getAppointments();
        for (int i = 0; i < list.size(); i++) {
            Appointment a = list.get(i);
            if (a.getDoctorId() == doctorId && a.getDate() != null && a.getDate().equals(date)) {
                result.add(a);
            }
        }
        return result;
    }

    @Override
    public List<Appointment> findByStatus(AppointmentStatus status) {
        List<Appointment> result = new ArrayList<Appointment>();
        List<Appointment> list = store.getAppointments();
        for (int i = 0; i < list.size(); i++) {
            if (list.get(i).getStatus() == status) {
                result.add(list.get(i));
            }
        }
        return result;
    }

    @Override
    public Appointment save(Appointment appointment) {
        appointment.setId(store.nextAppointmentId());
        if (appointment.getTurnNumber() == null || appointment.getTurnNumber().trim().isEmpty()) {
            appointment.setTurnNumber(store.nextTurnNumber(appointment.isWalkIn()));
        }
        store.getAppointments().add(appointment);
        return appointment;
    }

    @Override
    public void update(Appointment appointment) {
        List<Appointment> list = store.getAppointments();
        for (int i = 0; i < list.size(); i++) {
            if (list.get(i).getId() == appointment.getId()) {
                list.set(i, appointment);
                return;
            }
        }
    }

    @Override
    public void updateStatus(int appointmentId, AppointmentStatus newStatus) {
        Appointment appointment = findById(appointmentId);
        if (appointment != null) {
            appointment.setStatus(newStatus);
        }
    }

    @Override
    public void registerArrival(int appointmentId, LocalDateTime arrivalTime) {
        Appointment appointment = findById(appointmentId);
        if (appointment != null) {
            appointment.setStatus(AppointmentStatus.EN_ESPERA);
            appointment.setArrivalTime(arrivalTime);
        }
    }

    @Override
    public List<PrescriptionItem> findPrescriptionItems(int appointmentId) {
        List<PrescriptionItem> result = new ArrayList<PrescriptionItem>();
        List<PrescriptionItem> all = store.getPrescriptionItems();
        for (int i = 0; i < all.size(); i++) {
            PrescriptionItem item = all.get(i);
            if (item.getAppointmentId() == appointmentId) {
                result.add(item);
            }
        }
        return result;
    }

    @Override
    public void savePrescriptionItems(int appointmentId, List<PrescriptionItem> items) {
        List<PrescriptionItem> all = store.getPrescriptionItems();
        for (int i = all.size() - 1; i >= 0; i--) {
            if (all.get(i).getAppointmentId() == appointmentId) {
                all.remove(i);
            }
        }
        Appointment appointment = findById(appointmentId);
        List<PrescriptionItem> copy = new ArrayList<PrescriptionItem>();
        if (items != null) {
            for (int i = 0; i < items.size(); i++) {
                PrescriptionItem item = items.get(i);
                item.setAppointmentId(appointmentId);
                if (item.getId() <= 0) {
                    item.setId(store.nextPrescriptionItemId());
                }
                all.add(item);
                copy.add(item);
            }
        }
        if (appointment != null) {
            appointment.setPrescriptionItems(copy);
        }
    }
}
