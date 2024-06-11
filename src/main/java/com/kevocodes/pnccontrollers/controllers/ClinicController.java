package com.kevocodes.pnccontrollers.controllers;


import java.util.List;
import java.time.LocalDate;
import java.util.ArrayList;

import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.kevocodes.pnccontrollers.domain.dtos.ClinicResponseDTO;
import com.kevocodes.pnccontrollers.domain.dtos.GeneralResponse;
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

    private final UserService userSerice;

    private final AppointmentXUserService axuService;

    @GetMapping("/schedule")
    public ResponseEntity<GeneralResponse> getDoctorSchedule(@RequestParam("localDate") String localDate){
        LocalDate _localDate = LocalDate.parse(localDate);
        

        User doctor = userSerice.findByIdentifier(GetAuthenticatedUserNameHelper.getUserName());

        List<AppointmentXUser> axuList = axuService.getAllAppointmentsForDoctorByDate(doctor.getIdUser(), _localDate);

        List<ClinicResponseDTO> clinicResponse = new ArrayList<>();
        List<String> doctorsNames = new ArrayList<>();

        for(AppointmentXUser axu: axuList){
            List<AppointmentXUser> allAxuList = axuService.getAllByAppointmentId(axu.getAppointment().getIdAppointment());
            ClinicResponseDTO clinicResponseDTO = new ClinicResponseDTO();
            clinicResponseDTO.setIdAppointment(axu.getAppointment().getIdAppointment());
            
            for(AppointmentXUser auxiliarAxu: allAxuList){
                doctorsNames.add(auxiliarAxu.getUser().getUsername());

            }
            clinicResponse.add(clinicResponseDTO);
            doctorsNames.clear();

        }
        return new GeneralResponse
            .Builder()
            .data(clinicResponse)
            .build();
    }     
}