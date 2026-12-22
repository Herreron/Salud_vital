package com.saludvital.dao.mock;

import com.saludvital.dao.ServiceDAO;
import com.saludvital.model.AdditionalService;
import com.saludvital.model.AppointmentServiceCharge;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

// Implementación mock en memoria de ServiceDAO
public class MockServiceDAO implements ServiceDAO {

    private final MockDataStore store;

    public MockServiceDAO() {
        this.store = MockDataStore.getInstance();
    }

    @Override
    public List<AdditionalService> findAllServices() {
        return new ArrayList<AdditionalService>(store.getServices());
    }

    @Override
    public AdditionalService findServiceById(int id) {
        List<AdditionalService> list = store.getServices();
        for (int i = 0; i < list.size(); i++) {
            if (list.get(i).getId() == id) {
                return list.get(i);
            }
        }
        return null;
    }

    @Override
    public AdditionalService saveService(AdditionalService service) {
        service.setId(store.nextServiceId());
        store.getServices().add(service);
        return service;
    }

    @Override
    public void updateService(AdditionalService service) {
        List<AdditionalService> list = store.getServices();
        for (int i = 0; i < list.size(); i++) {
            if (list.get(i).getId() == service.getId()) {
                list.set(i, service);
                return;
            }
        }
    }

    @Override
    public void deleteService(int id) {
        List<AdditionalService> list = store.getServices();
        for (int i = 0; i < list.size(); i++) {
            if (list.get(i).getId() == id) {
                list.remove(i);
                return;
            }
        }
    }

    @Override
    public List<AppointmentServiceCharge> findAllCharges() {
        return new ArrayList<AppointmentServiceCharge>(store.getServiceCharges());
    }

    @Override
    public List<AppointmentServiceCharge> findChargesByAppointment(int appointmentId) {
        List<AppointmentServiceCharge> result = new ArrayList<AppointmentServiceCharge>();
        List<AppointmentServiceCharge> list = store.getServiceCharges();
        for (int i = 0; i < list.size(); i++) {
            if (list.get(i).getAppointmentId() == appointmentId) {
                result.add(list.get(i));
            }
        }
        return result;
    }

    @Override
    public List<AppointmentServiceCharge> findChargesByPatient(int patientId) {
        List<AppointmentServiceCharge> result = new ArrayList<AppointmentServiceCharge>();
        List<AppointmentServiceCharge> list = store.getServiceCharges();
        for (int i = 0; i < list.size(); i++) {
            if (list.get(i).getPatientId() == patientId) {
                result.add(list.get(i));
            }
        }
        return result;
    }

    @Override
    public AppointmentServiceCharge addCharge(AppointmentServiceCharge charge) {
        charge.setId(store.nextChargeId());
        if (charge.getChargedAt() == null) {
            charge.setChargedAt(LocalDateTime.now());
        }
        if (charge.getUnitCost() != null) {
            charge.setSubtotal(charge.getUnitCost().multiply(BigDecimal.valueOf(charge.getQuantity())));
        }
        store.getServiceCharges().add(charge);
        return charge;
    }

    @Override
    public void removeCharge(int chargeId) {
        List<AppointmentServiceCharge> list = store.getServiceCharges();
        for (int i = 0; i < list.size(); i++) {
            if (list.get(i).getId() == chargeId) {
                list.remove(i);
                return;
            }
        }
    }
}
