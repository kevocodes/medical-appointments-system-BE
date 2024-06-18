package com.kevocodes.pnccontrollers.services;

import java.util.List;
import java.util.UUID;

import com.kevocodes.pnccontrollers.domain.dtos.AppointmentApprovalDTO;
import com.kevocodes.pnccontrollers.domain.entities.Appointment;
import com.kevocodes.pnccontrollers.domain.entities.AppointmentXUser;

public interface AppointmentService {

    void createAppointment(Appointment object);
    Appointment findAppointment(UUID id);
    List<Appointment> readAllAppointmentsForPatient(UUID patiendId);
    List<AppointmentXUser> readAppointmentXUserForPatient(UUID patientId);
    void aproveAppointment(Appointment obj)throws Exception;
    List<Appointment> readAllAppointments();
    List<Appointment> readAllAppointmentsByStatus(String status);
    void rejectAppointment(Appointment obj)throws Exception;
    void cancelAppointment(Appointment obj)throws Exception;
    void executeAppointment(Appointment obj)throws Exception;
}
