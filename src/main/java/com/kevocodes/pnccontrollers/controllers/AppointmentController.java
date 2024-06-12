package com.kevocodes.pnccontrollers.controllers;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;

import com.kevocodes.pnccontrollers.domain.dtos.*;
import com.kevocodes.pnccontrollers.domain.entities.AppointmentXUser;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Qualifier;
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

        object.setAppointmentRequestDateTime(LocalDateTime.now());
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

        for(AppointmentXUserDTO array : obj.getAppointmentDetails()) {
            if (!appointmentXUserService.checkAllApointmentsForDoctors(array.getIdUser()))
                return GeneralResponse.builder()
                        .status(HttpStatus.CONFLICT)
                        .message("El doctor ya participa en una consulta")
                        .build();
        }
        appointmentService.aproveAppointment(modelMapper.map(obj, Appointment.class));
        User patient = userService.findById(appointmentService.findAppointment(obj.getIdAppointment()).getUser().getIdUser());
        userService.changeRoles(patient, Collections.singletonList("PATN"));
        return GeneralResponse.builder()
                .status(HttpStatus.OK)
                .message("Success")
                .build();
    }

    @PreAuthorize("hasAnyRole('PATIENT')")
    @GetMapping("/own")
    public ResponseEntity<GeneralResponse> getOwn() throws Exception{
        User patient = userService.findByIdentifier(GetAuthenticatedUserNameHelper.getUserName());

        List<AppointmentSolicitudeDTO> appointmentList =
                appointmentService
                        .readAllAppointmentsForPatient(patient.getIdUser())
                        .stream()
                        .map(a -> modelMapper.map(a, AppointmentSolicitudeDTO.class))
                        .toList();

        return GeneralResponse.builder().message("Success").data(appointmentList).build();
    }

    @PreAuthorize("hasAnyRole('DOCTOR')")
    @PostMapping("/finish")
    public ResponseEntity<GeneralResponse> finishAppointment(@RequestBody @Valid AppointmentFinishDTO obj){
        User doctor = userService.findByIdentifier(GetAuthenticatedUserNameHelper.getUserName());

        List<AppointmentXUser> list = appointmentXUserService.getAllAppointmentsForDoctors(doctor.getIdUser());

        if(list.stream().anyMatch(AXU -> AXU.getUser().getIdUser().equals(doctor.getIdUser()))){
            Appointment appointment = appointmentService.findAppointment(obj.getIdAppointment());
            appointment.setAppointmentEndDateTime(obj.getAppointmentEndDateTime());
            appointment.setStatus("Finalizada");
            appointmentService.createAppointment(appointment);
            return GeneralResponse.builder().message("Success").build();
        }
        else return GeneralResponse.builder().status(HttpStatus.UNAUTHORIZED).message("Este doctor no tiene la autorización").build();
    }
}
