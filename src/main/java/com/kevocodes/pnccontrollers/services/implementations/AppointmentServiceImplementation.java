package com.kevocodes.pnccontrollers.services.implementations;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

import com.kevocodes.pnccontrollers.domain.dtos.AppointmentApprovalDTO;
import com.kevocodes.pnccontrollers.services.AppointmentXUserService;
import org.springframework.boot.Banner;
import org.springframework.stereotype.Service;

import com.kevocodes.pnccontrollers.domain.entities.Appointment;
import com.kevocodes.pnccontrollers.domain.entities.AppointmentXUser;
import com.kevocodes.pnccontrollers.handlers.ModelNotFoundException;
import com.kevocodes.pnccontrollers.repositories.AppointmentRepository;
import com.kevocodes.pnccontrollers.repositories.AppointmentXUserRepository;
import com.kevocodes.pnccontrollers.services.AppointmentService;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class AppointmentServiceImplementation implements AppointmentService{

    private final AppointmentRepository repository;
    private final AppointmentXUserRepository repositoryAXU;
    private final AppointmentXUserService appointmentXUserService;

    @Override
    public void createAppointment(Appointment object) {

        repository.save(object);

    }

    @Override
    public Appointment findAppointment(UUID id) { return repository.findById(id).orElseThrow(() -> new ModelNotFoundException("Cita no encontrada")); }

    @Override
    public List<Appointment> readAllAppointmentsForPatient(UUID patiendId) {
        return repository.readAllPatientAppointments(patiendId);
    }

    @Override
    public List<AppointmentXUser> readAppointmentXUserForPatient(UUID patientId) {
        List<Appointment> appointments = readAllAppointmentsForPatient(patientId);

        return appointments.stream().flatMap(appointment->appointment.getAppointmentDetails().stream()).collect(Collectors.toList());
    }

    @Override
    public void aproveAppointment(Appointment obj) throws ModelNotFoundException{
        Appointment appointment = repository.findById(obj.getIdAppointment()).orElseThrow(() -> new ModelNotFoundException("Appointment not found"));
        appointment.setAppointmentDetails(obj.getAppointmentDetails());
        appointment.setStatus(obj.getStatus());
        appointment.setAppointmentEstimatedEndDateTime(obj.getAppointmentEstimatedEndDateTime());
        appointment.setAppointmentRealizationDateTime(obj.getAppointmentRealizationDateTime());
        repository.save(appointment);
    }

    @Override
    public List<Appointment> readAllAppointments() {
        return repository.findAll();
    }

    @Override
    public List<Appointment> readAllAppointmentsByStatus(String status) {
        return repository.getAllByStatus(status);
    }

    @Override
    public void rejectAppointment(Appointment obj) throws Exception {
        obj.setStatus("Rechazada");
        repository.save(obj);
    }

    @Override
    public void cancelAppointment(Appointment obj) throws Exception {
        obj.setStatus("Cancelada");
        repository.save(obj);
    }

    @Override
    public void executeAppointment(Appointment obj) throws Exception {
        obj.setStatus("En ejecución");
        repository.save(obj);
    }

}
