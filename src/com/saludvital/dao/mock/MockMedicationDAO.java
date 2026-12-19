package com.saludvital.dao.mock;

import com.saludvital.dao.MedicationDAO;
import com.saludvital.model.Medication;
import com.saludvital.model.PrescriptionItem;
import java.util.ArrayList;
import java.util.List;

// Implementación mock en memoria de MedicationDAO
public class MockMedicationDAO implements MedicationDAO {

    private final MockDataStore store;

    public MockMedicationDAO() {
        this.store = MockDataStore.getInstance();
    }

    @Override
    public List<Medication> findAll() {
        return new ArrayList<Medication>(store.getMedications());
    }

    @Override
    public List<Medication> findActive() {
        List<Medication> result = new ArrayList<Medication>();
        List<Medication> list = store.getMedications();
        for (int i = 0; i < list.size(); i++) {
            Medication m = list.get(i);
            if (m.isActive()) {
                result.add(m);
            }
        }
        return result;
    }

    @Override
    public Medication findById(int id) {
        List<Medication> list = store.getMedications();
        for (int i = 0; i < list.size(); i++) {
            if (list.get(i).getId() == id) {
                return list.get(i);
            }
        }
        return null;
    }

    @Override
    public Medication save(Medication medication) {
        medication.setId(store.nextMedicationId());
        store.getMedications().add(medication);
        return medication;
    }

    @Override
    public void update(Medication medication) {
        List<Medication> list = store.getMedications();
        for (int i = 0; i < list.size(); i++) {
            if (list.get(i).getId() == medication.getId()) {
                list.set(i, medication);
                return;
            }
        }
    }

    @Override
    public void delete(int id) {
        List<Medication> list = store.getMedications();
        for (int i = 0; i < list.size(); i++) {
            if (list.get(i).getId() == id) {
                list.remove(i);
                return;
            }
        }
    }

    @Override
    public List<PrescriptionItem> findAllPrescriptions() {
        return new ArrayList<PrescriptionItem>(store.getPrescriptionItems());
    }

    @Override
    public List<PrescriptionItem> findPrescriptionsByAppointment(int appointmentId) {
        List<PrescriptionItem> result = new ArrayList<PrescriptionItem>();
        List<PrescriptionItem> list = store.getPrescriptionItems();
        for (int i = 0; i < list.size(); i++) {
            PrescriptionItem item = list.get(i);
            if (item.getAppointmentId() == appointmentId) {
                result.add(item);
            }
        }
        return result;
    }

    @Override
    public PrescriptionItem savePrescriptionItem(PrescriptionItem item) {
        item.setId(store.nextPrescriptionItemId());
        store.getPrescriptionItems().add(item);
        return item;
    }

    @Override
    public void updatePrescriptionItem(PrescriptionItem item) {
        List<PrescriptionItem> list = store.getPrescriptionItems();
        for (int i = 0; i < list.size(); i++) {
            if (list.get(i).getId() == item.getId()) {
                list.set(i, item);
                return;
            }
        }
    }

    @Override
    public void removePrescriptionItem(int itemId) {
        List<PrescriptionItem> list = store.getPrescriptionItems();
        for (int i = 0; i < list.size(); i++) {
            if (list.get(i).getId() == itemId) {
                list.remove(i);
                return;
            }
        }
    }
}
