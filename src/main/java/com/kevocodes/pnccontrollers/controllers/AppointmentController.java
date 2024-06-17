package com.kevocodes.pnccontrollers.controllers;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;
import java.util.UUID;

import com.kevocodes.pnccontrollers.domain.dtos.*;
import com.kevocodes.pnccontrollers.domain.entities.AppointmentXUser;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.*;


import com.kevocodes.pnccontrollers.domain.entities.Appointment;
import com.kevocodes.pnccontrollers.domain.entities.User;
import com.kevocodes.pnccontrollers.services.AppointmentService;
import com.kevocodes.pnccontrollers.services.AppointmentXUserService;
import com.kevocodes.pnccontrollers.services.UserService;
import com.kevocodes.pnccontrollers.utils.GetAuthenticatedUserNameHelper;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/appointment")
@RequiredArgsConstructor
@CrossOrigin
public class AppointmentController {

    private final AppointmentService appointmentService;
    private final AppointmentXUserService appointmentXUserService;
    private final UserService userService;

    @Qualifier("defaultMapper")
    private final ModelMapper modelMapper;

    @PostMapping("/request")
    public ResponseEntity<GeneralResponse> createAppointment(@RequestBody @Valid AppointmentRequestDTO object){
        User user = userService.findByIdentifier(GetAuthenticatedUserNameHelper.getUserName());
        object.setIdUser(user.getIdUser());
        System.out.println(object.getAppointmentRequestDateTime());
        object.setStatus("Pendiente por aprobar");
        appointmentService.createAppointment(modelMapper.map(object, Appointment.class));

        return new GeneralResponse.Builder().build();
    }

    @PreAuthorize("hasAnyRole('ASSISTANT')")
    @PostMapping("/approve")
    public ResponseEntity<GeneralResponse> approveAppointment(@RequestBody @Valid AppointmentApprovalDTO obj) throws Exception {
        obj.setStatus("Pendiente de ejecución");

        for(AppointmentXUserDTO array : obj.getAppointmentDetails()) {
            User user = userService.findById(array.getIdUser());
            boolean isDoctor = user.getRoles().stream().anyMatch(r -> r.getId().equals("DCTR"));
            if (!isDoctor) return GeneralResponse.builder()
                    .status(HttpStatus.UNAUTHORIZED)
                    .message("Uno de los usuarios no es un doctor")
                    .build();
        }

        appointmentService.aproveAppointment(modelMapper.map(obj, Appointment.class));
        User patient = userService.findById(appointmentService.findAppointment(obj.getIdAppointment()).getUser().getIdUser());
        userService.setPatientRole(patient);
        return GeneralResponse.builder()
                .status(HttpStatus.OK)
                .message("Success")
                .build();
    }

    @PreAuthorize("hasAnyRole('ASSISTANT')")
    @PostMapping("/reject/{id}")
    public ResponseEntity<GeneralResponse> rejectAppointment(@PathVariable UUID id) throws Exception {
        Appointment appointment = appointmentService.findAppointment(id);

        if (appointment == null) {
            return GeneralResponse.builder()
                    .status(HttpStatus.NOT_FOUND)
                    .message("Solicitud de cita no encontrada")
                    .build();
        }

        appointmentService.rejectAppointment(appointment);

        return GeneralResponse.builder()
                .message("Solicitud de cita rechazada correctamente")
                .build();
    }

    @PreAuthorize("hasAnyRole('PATIENT')")
    @PostMapping("/cancel/{id}")
    public ResponseEntity<GeneralResponse> cancelAppointment(@PathVariable UUID id) throws Exception {
        Appointment appointment = appointmentService.findAppointment(id);

        if (appointment == null) {
            return GeneralResponse.builder()
                    .status(HttpStatus.NOT_FOUND)
                    .message("Solicitud de cita no encontrada")
                    .build();
        }

        appointmentService.cancelAppointment(appointment);

        return GeneralResponse.builder()
                .message("Solicitud de cita cancelada correctamente")
                .build();
    }

    @PreAuthorize("hasAnyRole('DOCTOR')")
    @PostMapping("/execute/{id}")
    public ResponseEntity<GeneralResponse> executeAppointment(@PathVariable UUID id) throws Exception {
        Appointment appointment = appointmentService.findAppointment(id);

        if (appointment == null) {
            return GeneralResponse.builder()
                    .status(HttpStatus.NOT_FOUND)
                    .message("Solicitud de cita no encontrada")
                    .build();
        }

        appointmentService.executeAppointment(appointment);

        return GeneralResponse.builder()
                .message("Cita puesta en ejecución")
                .build();
    }



    @PreAuthorize("hasAnyRole('PATIENT')")
    @GetMapping("/own")
    public ResponseEntity<GeneralResponse> getOwn(
            @RequestParam(required = false) String status
            ) throws Exception{
        User patient = userService.findByIdentifier(GetAuthenticatedUserNameHelper.getUserName());

        List<AppointmentSolicitudeDTO> appointmentList =
                appointmentService
                        .readAllAppointmentsForPatient(patient.getIdUser())
                        .stream()
                        .map(a -> modelMapper.map(a, AppointmentSolicitudeDTO.class))
                        .toList();

        if (status == null) {
            return GeneralResponse.builder()
                    .message("Success")
                    .data(appointmentList)
                    .build();
        }

        return GeneralResponse.builder()
                .message("Success")
                .data(
                        appointmentList.stream()
                                .filter(ap -> ap.getStatus().equals(status))
                                .toList()
                )
                .build();

    }

    @PreAuthorize("hasAnyRole('ASSISTANT')")
    @GetMapping("/pending")
    public ResponseEntity<GeneralResponse> getPending() {
        List<Appointment> appointments = appointmentService.readAllAppointmentsByStatus("Pendiente por aprobar");

        return GeneralResponse.builder()
                .data(appointments)
                .build();
    }

    @PreAuthorize("hasAnyRole('DOCTOR')")
    @PostMapping("/finish")
    public ResponseEntity<GeneralResponse> finishAppointment(@RequestBody @Valid AppointmentFinishDTO obj){
        Appointment appointmentToValidate = appointmentService.findAppointment(obj.getIdAppointment());

        if (appointmentToValidate == null) {
            return GeneralResponse.builder()
                    .status(HttpStatus.NOT_FOUND)
                    .message("Cita no encontrada")
                    .build();
        }

        if (appointmentToValidate.getStatus().equals("Finalizada")) {
            return GeneralResponse.builder()
                    .status(HttpStatus.CONFLICT)
                    .message("La cita ya ha finalizado")
                    .build();
        }

        User doctor = userService.findByIdentifier(GetAuthenticatedUserNameHelper.getUserName());

        List<AppointmentXUser> list = appointmentXUserService.getAllAppointmentsForDoctors(doctor.getIdUser());

        System.out.println(LocalDateTime.now());

        if(list.stream().anyMatch(AXU -> AXU.getUser().getIdUser().equals(doctor.getIdUser()))){
            Appointment appointment = appointmentService.findAppointment(obj.getIdAppointment());
            appointment.setAppointmentEndDateTime(LocalDateTime.now());
            appointment.setStatus("Finalizada");
            appointmentService.createAppointment(appointment);
            return GeneralResponse.builder().message("Success").build();
        }
        else return GeneralResponse.builder().status(HttpStatus.UNAUTHORIZED).message("Este doctor no tiene la autorización").build();
    }

    @PreAuthorize("hasAnyRole('ASSISTANT', 'DOCTOR')")
    @GetMapping("/{id}")
    public ResponseEntity<GeneralResponse> getAppointmentById(@PathVariable UUID id){
        Appointment appointment = appointmentService.findAppointment(id);

        if (appointment == null) return GeneralResponse.builder().status(HttpStatus.NOT_FOUND).build();

        return GeneralResponse.builder()
                .data(appointment)
                .build();
    }
}
