package com.saludvital.dao.mock;

import com.saludvital.dao.CatalogDAO;
import com.saludvital.model.ClinicalSpecialty;
import com.saludvital.model.ConsultationType;
import com.saludvital.model.InsuranceAgreement;
import com.saludvital.model.Insurer;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

// Implementación mock en memoria de CatalogDAO
public class MockCatalogDAO implements CatalogDAO {

    private final MockDataStore store;

    public MockCatalogDAO() {
        this.store = MockDataStore.getInstance();
    }

    @Override
    public List<ClinicalSpecialty> findAllSpecialties() {
        return new ArrayList<ClinicalSpecialty>(store.getSpecialties());
    }

    @Override
    public ClinicalSpecialty findSpecialtyById(int id) {
        List<ClinicalSpecialty> list = store.getSpecialties();
        for (int i = 0; i < list.size(); i++) {
            if (list.get(i).getId() == id) {
                return list.get(i);
            }
        }
        return null;
    }

    @Override
    public ClinicalSpecialty saveSpecialty(ClinicalSpecialty specialty) {
        specialty.setId(store.nextSpecialtyId());
        store.getSpecialties().add(specialty);
        return specialty;
    }

    @Override
    public void updateSpecialty(ClinicalSpecialty specialty) {
        List<ClinicalSpecialty> list = store.getSpecialties();
        for (int i = 0; i < list.size(); i++) {
            if (list.get(i).getId() == specialty.getId()) {
                list.set(i, specialty);
                return;
            }
        }
    }

    @Override
    public void deleteSpecialty(int id) {
        List<ClinicalSpecialty> list = store.getSpecialties();
        for (int i = 0; i < list.size(); i++) {
            if (list.get(i).getId() == id) {
                list.remove(i);
                return;
            }
        }
    }

    @Override
    public List<ConsultationType> findAllConsultationTypes() {
        return new ArrayList<ConsultationType>(store.getConsultationTypes());
    }

    @Override
    public ConsultationType findConsultationTypeById(int id) {
        List<ConsultationType> list = store.getConsultationTypes();
        for (int i = 0; i < list.size(); i++) {
            if (list.get(i).getId() == id) {
                return list.get(i);
            }
        }
        return null;
    }

    @Override
    public ConsultationType saveConsultationType(ConsultationType type) {
        type.setId(store.nextConsultationTypeId());
        store.getConsultationTypes().add(type);
        return type;
    }

    @Override
    public void updateConsultationType(ConsultationType type) {
        List<ConsultationType> list = store.getConsultationTypes();
        for (int i = 0; i < list.size(); i++) {
            if (list.get(i).getId() == type.getId()) {
                list.set(i, type);
                return;
            }
        }
    }

    @Override
    public void updateConsultationTypeCost(int id, BigDecimal newCost) {
        ConsultationType type = findConsultationTypeById(id);
        if (type != null && newCost != null) {
            type.setBaseCost(newCost);
        }
    }

    @Override
    public void deleteConsultationType(int id) {
        List<ConsultationType> list = store.getConsultationTypes();
        for (int i = 0; i < list.size(); i++) {
            if (list.get(i).getId() == id) {
                list.remove(i);
                return;
            }
        }
    }

    @Override
    public List<Insurer> findAllInsurers() {
        return new ArrayList<Insurer>(store.getInsurers());
    }

    @Override
    public Insurer findInsurerById(int id) {
        List<Insurer> list = store.getInsurers();
        for (int i = 0; i < list.size(); i++) {
            if (list.get(i).getId() == id) {
                return list.get(i);
            }
        }
        return null;
    }

    @Override
    public Insurer saveInsurer(Insurer insurer) {
        insurer.setId(store.nextInsurerId());
        store.getInsurers().add(insurer);
        return insurer;
    }

    @Override
    public void updateInsurer(Insurer insurer) {
        List<Insurer> list = store.getInsurers();
        for (int i = 0; i < list.size(); i++) {
            if (list.get(i).getId() == insurer.getId()) {
                list.set(i, insurer);
                return;
            }
        }
    }

    @Override
    public void deleteInsurer(int id) {
        List<Insurer> list = store.getInsurers();
        for (int i = 0; i < list.size(); i++) {
            if (list.get(i).getId() == id) {
                list.remove(i);
                return;
            }
        }
    }

    @Override
    public List<InsuranceAgreement> findAllAgreements() {
        return new ArrayList<InsuranceAgreement>(store.getAgreements());
    }

    @Override
    public List<InsuranceAgreement> findActiveAgreements() {
        List<InsuranceAgreement> result = new ArrayList<InsuranceAgreement>();
        List<InsuranceAgreement> list = store.getAgreements();
        for (int i = 0; i < list.size(); i++) {
            if (list.get(i).isCurrentlyValid()) {
                result.add(list.get(i));
            }
        }
        return result;
    }

    @Override
    public InsuranceAgreement findAgreementById(int id) {
        List<InsuranceAgreement> list = store.getAgreements();
        for (int i = 0; i < list.size(); i++) {
            if (list.get(i).getId() == id) {
                return list.get(i);
            }
        }
        return null;
    }

    @Override
    public InsuranceAgreement saveAgreement(InsuranceAgreement agreement) {
        agreement.setId(store.nextAgreementId());
        store.getAgreements().add(agreement);
        return agreement;
    }

    @Override
    public void updateAgreement(InsuranceAgreement agreement) {
        List<InsuranceAgreement> list = store.getAgreements();
        for (int i = 0; i < list.size(); i++) {
            if (list.get(i).getId() == agreement.getId()) {
                list.set(i, agreement);
                return;
            }
        }
    }

    @Override
    public void deleteAgreement(int id) {
        List<InsuranceAgreement> list = store.getAgreements();
        for (int i = 0; i < list.size(); i++) {
            if (list.get(i).getId() == id) {
                list.remove(i);
                return;
            }
        }
    }
}
