package com.kevocodes.pnccontrollers.domain.dtos;

import java.util.UUID;
import java.util.List;

import com.kevocodes.pnccontrollers.domain.entities.Appointment;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ClinicResponseDTO {

    private Appointment appointment;

    private List<String> doctors;

    private List<String> record;
    
}
