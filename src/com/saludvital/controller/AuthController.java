package com.saludvital.controller;

import com.saludvital.dao.DoctorDAO;
import com.saludvital.dao.UserDAO;
import com.saludvital.model.Doctor;
import com.saludvital.model.Employee;
import com.saludvital.model.UserRole;
import com.saludvital.view.MainFrame;
import com.saludvital.view.panels.AdminPanel;
import com.saludvital.view.panels.DoctorPanel;
import com.saludvital.view.panels.LoginPanel;
import com.saludvital.view.panels.ReceptionPanel;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.List;

// Controla la autenticación y redirige a la vista correspondiente según el rol del empleado
public class AuthController {

    private final MainFrame mainFrame;
    private final UserDAO userDAO;
    private final DoctorDAO doctorDAO;
    private final ReceptionController receptionController;
    private final BillingController billingController;
    private final DoctorController doctorController;
    private final AdminController adminController;

    public AuthController(MainFrame mainFrame, UserDAO userDAO, DoctorDAO doctorDAO,
                          DoctorController doctorController) {
        this(mainFrame, userDAO, doctorDAO, null, null, doctorController, null);
    }

    public AuthController(MainFrame mainFrame, UserDAO userDAO, DoctorDAO doctorDAO,
                          ReceptionController receptionController, BillingController billingController,
                          DoctorController doctorController, AdminController adminController) {
        this.mainFrame = mainFrame;
        this.userDAO = userDAO;
        this.doctorDAO = doctorDAO;
        this.receptionController = receptionController;
        this.billingController = billingController;
        this.doctorController = doctorController;
        this.adminController = adminController;
        initController();
    }

    private void initController() {
        LoginPanel loginPanel = mainFrame.getLoginPanel();
        loginPanel.addLoginListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                handleLogin();
            }
        });
    }

    private void handleLogin() {
        LoginPanel loginPanel = mainFrame.getLoginPanel();
        loginPanel.clearError();

        String username = loginPanel.getUsername();
        String password = loginPanel.getPassword();

        if (username.isEmpty() || password.isEmpty()) {
            loginPanel.showError("Ingresa tu usuario y contraseña para continuar.");
            return;
        }

        Employee employee = userDAO.authenticate(username, password);
        if (employee == null) {
            loginPanel.showError("Usuario o contraseña incorrecta");
            return;
        }

        routeAuthenticatedEmployee(employee);
    }

    private void routeAuthenticatedEmployee(Employee employee) {
        UserRole role = employee.getRole();

        if (role == UserRole.RECEPTIONIST) {
            ReceptionPanel receptionPanel = mainFrame.getReceptionPanel();
            receptionPanel.getHeaderPanel().setUserProfile(employee.getName(), "Recepción");
            if (receptionController != null) {
                receptionController.refreshCatalogs();
            }
            if (billingController != null) {
                billingController.setActiveCashierName(employee.getName());
            }
            receptionPanel.showModuleTab(ReceptionPanel.TAB_CLINICAL);
            mainFrame.showView(MainFrame.RECEPTION_VIEW);
        } else if (role == UserRole.DOCTOR) {
            Doctor linkedDoctor = resolveDoctorForEmployee(employee);
            if (doctorController != null && linkedDoctor != null) {
                doctorController.setActiveDoctor(linkedDoctor);
            } else {
                mainFrame.getDoctorPanel().getHeaderPanel().setUserProfile(employee.getName(), "Médico");
            }
            mainFrame.getDoctorPanel().showDoctorTab(DoctorPanel.TAB_AGENDA);
            mainFrame.showView(MainFrame.DOCTOR_VIEW);
        } else if (role == UserRole.ADMINISTRATOR || role == UserRole.DIRECTOR) {
            AdminPanel adminPanel = mainFrame.getAdminPanel();
            adminPanel.getHeaderPanel().setUserProfile(employee.getName(), role.getDisplayName());
            if (adminController != null) {
                adminController.refreshAllViews();
            }
            adminPanel.showAdminTab(AdminPanel.TAB_CATALOGS);
            mainFrame.showView(MainFrame.ADMIN_VIEW);
        } else {
            mainFrame.getLoginPanel().showError("El rol asignado no tiene una vista configurada.");
        }
    }

    private Doctor resolveDoctorForEmployee(Employee employee) {
        if (employee.getLinkedDoctorId() != null) {
            Doctor byId = doctorDAO.findById(employee.getLinkedDoctorId());
            if (byId != null) {
                return byId;
            }
        }
        List<Doctor> doctors = doctorDAO.findAll();
        for (int i = 0; i < doctors.size(); i++) {
            Doctor doc = doctors.get(i);
            boolean matchDoc = employee.getDocumentNumber() != null
                    && doc.getDocumentNumber() != null
                    && employee.getDocumentNumber().equalsIgnoreCase(doc.getDocumentNumber());
            boolean matchEmail = employee.getEmail() != null
                    && doc.getEmail() != null
                    && employee.getEmail().equalsIgnoreCase(doc.getEmail());
            boolean matchName = employee.getName() != null
                    && doc.getName() != null
                    && employee.getName().equalsIgnoreCase(doc.getName());
            if (matchDoc || matchEmail || matchName) {
                return doc;
            }
        }
        return null;
    }
}
