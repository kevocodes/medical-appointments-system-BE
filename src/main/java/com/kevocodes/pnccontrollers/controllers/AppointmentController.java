package com.kevocodes.pnccontrollers.controllers;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.kevocodes.pnccontrollers.domain.dtos.AppointmentRequestDTO;
import com.kevocodes.pnccontrollers.domain.dtos.AppointmentXUserDTO;
import com.kevocodes.pnccontrollers.domain.dtos.GeneralResponse;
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

    @GetMapping("/get-all-appointments")
    public ResponseEntity<GeneralResponse> getAllAppointments(){

        List<AppointmentRequestDTO> appointmentList = appointmentService.readAllAppointments().stream().map(appointment -> modelMapper.map(appointment, AppointmentRequestDTO.class)).toList();
        return new GeneralResponse.Builder().data(appointmentList).build();
    }

    @GetMapping("/get-my-appointments")
    public ResponseEntity<GeneralResponse> getAppointmentsAsPatient(){
        User user = userService.findByIdentifier(GetAuthenticatedUserNameHelper.getUserName());

        List<AppointmentXUserDTO> myAppointments =  appointmentService
            .readAppointmentXUserForPatient(user.getIdUser())
            .stream()
            .map(a -> modelMapper.map(a, AppointmentXUserDTO.class))
            .toList();

        return new GeneralResponse.Builder()
            .data(myAppointments)
            .build();
    }

    @GetMapping("/get-my-appointments-request")
    public ResponseEntity<GeneralResponse> getAppointmentsRequestAsPatien(){
        User user = userService.findByIdentifier(GetAuthenticatedUserNameHelper.getUserName());

        List<AppointmentRequestDTO> myAppointments = appointmentService
            .readAllAppointmentsForPatient(user.getIdUser())
            .stream()
            .map(a -> modelMapper.map(a, AppointmentRequestDTO.class))
            .toList();

        return new GeneralResponse.Builder()
            .data(myAppointments)
            .build();
    }

    @GetMapping("/clinic/schedule")
    public ResponseEntity<GeneralResponse> getAppointmentAsDoctor(@RequestParam LocalDate dateParam){
        User user = userService.findByIdentifier(GetAuthenticatedUserNameHelper.getUserName());

        List<AppointmentXUserDTO> requestedAppointments = appointmentXUserService
            .readAllApointmentsForDoctors(user.getIdUser())
            .stream()
            .map(a -> modelMapper.map(a, AppointmentXUserDTO.class))
            .toList();

        return new GeneralResponse.Builder()
            .data(requestedAppointments)
            .build();
    }
}
