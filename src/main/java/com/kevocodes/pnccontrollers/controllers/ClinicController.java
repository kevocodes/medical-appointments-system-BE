package com.kevocodes.pnccontrollers.controllers;

import java.util.UUID;
import java.util.stream.Collectors;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.kevocodes.pnccontrollers.domain.dtos.GeneralResponse;
import com.kevocodes.pnccontrollers.domain.dtos.ClinicDtos.UserAppointmentDTO;
import com.kevocodes.pnccontrollers.domain.entities.AppointmentXUser;
import com.kevocodes.pnccontrollers.domain.entities.User;
import com.kevocodes.pnccontrollers.services.AppointmentXUserService;
import com.kevocodes.pnccontrollers.services.UserService;
import com.kevocodes.pnccontrollers.utils.GetAuthenticatedUserNameHelper;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/clinic")
@RequiredArgsConstructor
public class ClinicController {

    @Qualifier("defaultMapper")
    private final ModelMapper modelMapper;
    
    private final UserService userService;
    private final AppointmentXUserService appointmentXUserService;


    @PreAuthorize("hasRole('doctor')")
    @GetMapping("/schedule")
    public ResponseEntity<GeneralResponse> getDoctorSchedule(@RequestParam LocalDateTime dateTime){
        User user = userService.findByIdentifier(GetAuthenticatedUserNameHelper.getUserName());

        List<AppointmentXUser> appointmentXUsers = appointmentXUserService.readAllApointmentsForDoctors(user.getIdUser());
        
        Map<UUID, List<UserAppointmentDTO>> appointmentsMap = new HashMap<>();

        for(AppointmentXUser auxObject: appointmentXUsers){
            List<AppointmentXUser> auxiliarAXU2 = appointmentXUserService.readAllByAppointmentId(auxObject.getAppointment().getIdAppointment());

            List<UserAppointmentDTO> auxList = auxiliarAXU2
                .stream()
                .map(a -> modelMapper.map(a, UserAppointmentDTO.class))
                .collect(Collectors.toList());
            appointmentsMap.put(auxObject.getAppointment().getIdAppointment(), auxList);
        }

        return new GeneralResponse.Builder()
            .data(appointmentXUsers)
            .build();

    }
}
