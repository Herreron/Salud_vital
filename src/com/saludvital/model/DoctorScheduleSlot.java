package com.saludvital.model;

import java.time.LocalDate;
import java.time.LocalTime;

// Turno o franja horaria disponible de un médico
public class DoctorScheduleSlot {

    private int id;
    private int doctorId;
    private String doctorName;
    private int specialtyId;
    private String specialtyName;
    private LocalDate date;
    private LocalTime startTime;
    private LocalTime endTime;
    private String consultationRoom;
    private boolean available;

    public DoctorScheduleSlot() {
        this.available = true;
    }

    public DoctorScheduleSlot(int id, int doctorId, String doctorName, int specialtyId,
                              String specialtyName, LocalDate date, LocalTime startTime,
                              LocalTime endTime, String consultationRoom, boolean available) {
        this.id = id;
        this.doctorId = doctorId;
        this.doctorName = doctorName;
        this.specialtyId = specialtyId;
        this.specialtyName = specialtyName;
        this.date = date;
        this.startTime = startTime;
        this.endTime = endTime;
        this.consultationRoom = consultationRoom;
        this.available = available;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getDoctorId() {
        return doctorId;
    }

    public void setDoctorId(int doctorId) {
        this.doctorId = doctorId;
    }

    public String getDoctorName() {
        return doctorName;
    }

    public void setDoctorName(String doctorName) {
        this.doctorName = doctorName;
    }

    public int getSpecialtyId() {
        return specialtyId;
    }

    public void setSpecialtyId(int specialtyId) {
        this.specialtyId = specialtyId;
    }

    public String getSpecialtyName() {
        return specialtyName;
    }

    public void setSpecialtyName(String specialtyName) {
        this.specialtyName = specialtyName;
    }

    public LocalDate getDate() {
        return date;
    }

    public void setDate(LocalDate date) {
        this.date = date;
    }

    public LocalTime getStartTime() {
        return startTime;
    }

    public void setStartTime(LocalTime startTime) {
        this.startTime = startTime;
    }

    public LocalTime getEndTime() {
        return endTime;
    }

    public void setEndTime(LocalTime endTime) {
        this.endTime = endTime;
    }

    public String getConsultationRoom() {
        return consultationRoom;
    }

    public void setConsultationRoom(String consultationRoom) {
        this.consultationRoom = consultationRoom;
    }

    public boolean isAvailable() {
        return available;
    }

    public void setAvailable(boolean available) {
        this.available = available;
    }
}
