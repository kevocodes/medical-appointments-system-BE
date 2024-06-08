package com.kevocodes.pnccontrollers.domain.dtos.ClinicDtos;

import java.util.UUID;

import com.fasterxml.jackson.annotation.JsonBackReference;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;



@Data
@AllArgsConstructor
@NoArgsConstructor
public class UserAppointmentDTO {

    private UUID idAppointmentXUser;

    private UUID idUser;

    @JsonBackReference
    private SelectedAppointmentDTO appointment;

    private String idSpecialty;
    
}
