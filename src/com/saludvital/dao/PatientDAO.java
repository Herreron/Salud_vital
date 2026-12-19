package com.saludvital.dao;

import com.saludvital.model.Patient;
import java.util.List;

// Contrato para gestionar pacientes y su categoría (afiliado, particular o convenio empresarial)
public interface PatientDAO {

    List<Patient> findAll();

    Patient findById(int id);

    Patient findByDocument(String documentNumber);

    Patient findByDocumentTypeAndNumber(String documentType, String documentNumber);

    List<Patient> search(String query);

    Patient save(Patient patient);

    void update(Patient patient);
}
