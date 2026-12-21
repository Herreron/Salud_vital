package com.saludvital;

import com.formdev.flatlaf.FlatLightLaf;
import com.saludvital.config.DaoFactory;
import com.saludvital.config.DatabaseConnection;
import com.saludvital.controller.AdminController;
import com.saludvital.controller.AuthController;
import com.saludvital.controller.BillingController;
import com.saludvital.controller.DoctorController;
import com.saludvital.controller.ReceptionController;
import com.saludvital.dao.AppointmentDAO;
import com.saludvital.dao.CatalogDAO;
import com.saludvital.dao.DoctorDAO;
import com.saludvital.dao.InvoiceDAO;
import com.saludvital.dao.MedicationDAO;
import com.saludvital.dao.PatientDAO;
import com.saludvital.dao.ReportDAO;
import com.saludvital.dao.ServiceDAO;
import com.saludvital.dao.UserDAO;
import com.saludvital.util.ResourceManager;
import com.saludvital.view.MainFrame;
import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;

public class App {
    public static void main(String[] args) {

        // Librería FlatLaf para el frontend
        FlatLightLaf.setup();
        ResourceManager.configureGlobalAppIcons();

        // Abrimos un nuevo hilo para ejecutar la interfaz gráfica
        SwingUtilities.invokeLater(new Runnable() {
            @Override
            public void run() {
                if (DaoFactory.isUsingJdbc() && !DatabaseConnection.testConnection()) {
                    JOptionPane.showMessageDialog(
                            null,
                            "No se pudo conectar con PostgreSQL.\n"
                            + "Verifica que el servicio esté activo y revisa usuario, contraseña y base de datos\n"
                            + "en 'config/db.properties' (o en las variables de entorno DB_*).",
                            "Error de conexión a PostgreSQL",
                            JOptionPane.ERROR_MESSAGE
                    );
                    return;
                }

                UserDAO userDAO = DaoFactory.createUserDAO();
                PatientDAO patientDAO = DaoFactory.createPatientDAO();
                CatalogDAO catalogDAO = DaoFactory.createCatalogDAO();
                DoctorDAO doctorDAO = DaoFactory.createDoctorDAO();
                AppointmentDAO appointmentDAO = DaoFactory.createAppointmentDAO();
                ServiceDAO serviceDAO = DaoFactory.createServiceDAO();
                MedicationDAO medicationDAO = DaoFactory.createMedicationDAO();
                InvoiceDAO invoiceDAO = DaoFactory.createInvoiceDAO();
                ReportDAO reportDAO = DaoFactory.createReportDAO();

                final MainFrame mainFrame = new MainFrame();

                Runnable logoutAction = new Runnable() {
                    @Override
                    public void run() {
                        mainFrame.logout();
                    }
                };

                final ReceptionController receptionController = new ReceptionController(
                        mainFrame.getReceptionPanel(),
                        patientDAO,
                        catalogDAO,
                        doctorDAO,
                        appointmentDAO,
                        logoutAction
                );

                final BillingController billingController = new BillingController(
                        mainFrame.getReceptionPanel().getBillingPanel(),
                        patientDAO,
                        catalogDAO,
                        appointmentDAO,
                        invoiceDAO,
                        serviceDAO,
                        medicationDAO,
                        new Runnable() {
                            @Override
                            public void run() {
                                receptionController.refreshPatientBannerFromExternal();
                            }
                        }
                );
                billingController.setOnPatientChanged(new Runnable() {
                    @Override
                    public void run() {
                        receptionController.syncPatientFromBilling(billingController.getCurrentPatient());
                    }
                });
                receptionController.setBillingController(billingController);

                final DoctorController doctorController = new DoctorController(
                        mainFrame.getDoctorPanel(),
                        doctorDAO,
                        patientDAO,
                        appointmentDAO,
                        serviceDAO,
                        medicationDAO,
                        invoiceDAO,
                        logoutAction
                );

                final AdminController adminController = new AdminController(
                        mainFrame.getAdminPanel(),
                        catalogDAO,
                        serviceDAO,
                        medicationDAO,
                        userDAO,
                        doctorDAO,
                        patientDAO,
                        appointmentDAO,
                        invoiceDAO,
                        reportDAO,
                        logoutAction
                );

                mainFrame.setOnLogoutCallback(new Runnable() {
                    @Override
                    public void run() {
                        receptionController.resetSession();
                        billingController.resetSession();
                        doctorController.resetSession();
                        adminController.resetSession();
                    }
                });

                new AuthController(
                        mainFrame,
                        userDAO,
                        doctorDAO,
                        receptionController,
                        billingController,
                        doctorController,
                        adminController
                );
                mainFrame.run();
            }
        });
    }
}
