package com.saludvital.dao.mock;

import com.saludvital.dao.PatientDAO;
import com.saludvital.model.Patient;
import java.util.ArrayList;
import java.util.List;

// Implementación mock en memoria de PatientDAO
public class MockPatientDAO implements PatientDAO {

    private final MockDataStore store;

    public MockPatientDAO() {
        this.store = MockDataStore.getInstance();
    }

    @Override
    public List<Patient> findAll() {
        return new ArrayList<Patient>(store.getPatients());
    }

    @Override
    public Patient findById(int id) {
        List<Patient> patients = store.getPatients();
        for (int i = 0; i < patients.size(); i++) {
            if (patients.get(i).getId() == id) {
                return patients.get(i);
            }
        }
        return null;
    }

    @Override
    public Patient findByDocument(String documentNumber) {
        if (documentNumber == null) {
            return null;
        }
        String trimmed = documentNumber.trim();
        List<Patient> patients = store.getPatients();
        for (int i = 0; i < patients.size(); i++) {
            Patient p = patients.get(i);
            if (p.getDocumentNumber() != null && p.getDocumentNumber().equalsIgnoreCase(trimmed)) {
                return p;
            }
        }
        return null;
    }

    @Override
    public Patient findByDocumentTypeAndNumber(String documentType, String documentNumber) {
        if (documentNumber == null) {
            return null;
        }
        String trimmedDoc = documentNumber.trim();
        String trimmedType = "";
        if (documentType != null) {
            trimmedType = documentType.trim();
        }
        List<Patient> patients = store.getPatients();
        for (int i = 0; i < patients.size(); i++) {
            Patient p = patients.get(i);
            boolean docMatches = p.getDocumentNumber() != null
                    && p.getDocumentNumber().equalsIgnoreCase(trimmedDoc);
            boolean typeMatches = trimmedType.isEmpty()
                    || (p.getDocumentType() != null && p.getDocumentType().equalsIgnoreCase(trimmedType));
            if (docMatches && typeMatches) {
                return p;
            }
        }
        return null;
    }

    @Override
    public List<Patient> search(String query) {
        List<Patient> result = new ArrayList<Patient>();
        if (query == null || query.trim().isEmpty()) {
            return findAll();
        }
        String normalized = query.trim().toLowerCase();
        List<Patient> patients = store.getPatients();
        for (int i = 0; i < patients.size(); i++) {
            Patient p = patients.get(i);
            boolean matchName = p.getName() != null && p.getName().toLowerCase().contains(normalized);
            boolean matchDoc = p.getDocumentNumber() != null
                    && p.getDocumentNumber().toLowerCase().contains(normalized);
            if (matchName || matchDoc) {
                result.add(p);
            }
        }
        return result;
    }

    @Override
    public Patient save(Patient patient) {
        int newId = store.nextPatientId();
        patient.setId(newId);
        if (patient.getMedicalRecordNumber() == null || patient.getMedicalRecordNumber().trim().isEmpty()) {
            patient.setMedicalRecordNumber("HC-2026-00" + newId);
        }
        store.getPatients().add(patient);
        return patient;
    }

    @Override
    public void update(Patient patient) {
        List<Patient> patients = store.getPatients();
        for (int i = 0; i < patients.size(); i++) {
            if (patients.get(i).getId() == patient.getId()) {
                patients.set(i, patient);
                return;
            }
        }
    }
}
