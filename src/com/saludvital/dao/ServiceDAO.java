package com.saludvital.dao;

import com.saludvital.model.AdditionalService;
import com.saludvital.model.AppointmentServiceCharge;
import java.util.List;

// Contrato para catálogo de servicios adicionales y cargos a la cuenta del paciente
public interface ServiceDAO {

    List<AdditionalService> findAllServices();

    AdditionalService findServiceById(int id);

    AdditionalService saveService(AdditionalService service);

    void updateService(AdditionalService service);

    void deleteService(int id);

    List<AppointmentServiceCharge> findAllCharges();

    List<AppointmentServiceCharge> findChargesByAppointment(int appointmentId);

    List<AppointmentServiceCharge> findChargesByPatient(int patientId);

    AppointmentServiceCharge addCharge(AppointmentServiceCharge charge);

    void removeCharge(int chargeId);
}
