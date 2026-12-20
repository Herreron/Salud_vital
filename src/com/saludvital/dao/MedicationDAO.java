package com.saludvital.dao;

import com.saludvital.model.Medication;
import com.saludvital.model.PrescriptionItem;
import java.util.List;

// Contrato para catálogo de medicamentos y recetas médicas asociadas a citas
public interface MedicationDAO {

    List<Medication> findAll();

    List<Medication> findActive();

    Medication findById(int id);

    Medication save(Medication medication);

    void update(Medication medication);

    void delete(int id);

    List<PrescriptionItem> findAllPrescriptions();

    List<PrescriptionItem> findPrescriptionsByAppointment(int appointmentId);

    PrescriptionItem savePrescriptionItem(PrescriptionItem item);

    void updatePrescriptionItem(PrescriptionItem item);

    void removePrescriptionItem(int itemId);
}
