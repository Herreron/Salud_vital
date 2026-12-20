package com.saludvital.dao;

import com.saludvital.model.ClinicalSpecialty;
import com.saludvital.model.ConsultationType;
import com.saludvital.model.InsuranceAgreement;
import com.saludvital.model.Insurer;
import java.math.BigDecimal;
import java.util.List;

// Contrato para gestionar catálogos de especialidades, costos de consulta, aseguradoras y convenios
public interface CatalogDAO {

    List<ClinicalSpecialty> findAllSpecialties();

    ClinicalSpecialty findSpecialtyById(int id);

    ClinicalSpecialty saveSpecialty(ClinicalSpecialty specialty);

    void updateSpecialty(ClinicalSpecialty specialty);

    void deleteSpecialty(int id);

    List<ConsultationType> findAllConsultationTypes();

    ConsultationType findConsultationTypeById(int id);

    ConsultationType saveConsultationType(ConsultationType type);

    void updateConsultationType(ConsultationType type);

    void updateConsultationTypeCost(int id, BigDecimal newCost);

    void deleteConsultationType(int id);

    List<Insurer> findAllInsurers();

    Insurer findInsurerById(int id);

    Insurer saveInsurer(Insurer insurer);

    void updateInsurer(Insurer insurer);

    void deleteInsurer(int id);

    List<InsuranceAgreement> findAllAgreements();

    List<InsuranceAgreement> findActiveAgreements();

    InsuranceAgreement findAgreementById(int id);

    InsuranceAgreement saveAgreement(InsuranceAgreement agreement);

    void updateAgreement(InsuranceAgreement agreement);

    void deleteAgreement(int id);
}
