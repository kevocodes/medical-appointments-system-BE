package com.kevocodes.pnccontrollers.domain.dtos.ClinicDtos;

import java.time.LocalDateTime;
import java.util.UUID;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;



@Data
@AllArgsConstructor
@NoArgsConstructor
public class SelectedAppointmentDTO {

    private UUID idAppointment;


    private LocalDateTime appointmentRequestDateTime;

    private LocalDateTime appointmentEstimatedEndDateTime;
    
}
