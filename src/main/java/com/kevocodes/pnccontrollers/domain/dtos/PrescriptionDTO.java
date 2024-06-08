package com.kevocodes.pnccontrollers.domain.dtos;

import java.time.LocalDateTime;
import java.util.UUID;

import org.hibernate.validator.constraints.Length;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.kevocodes.pnccontrollers.domain.entities.Appointment;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class PrescriptionDTO {

    private UUID idPrescription;

    private AppointmentDTO appointment;

    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    private LocalDateTime prescriptionEndLocalDateTime;

    private String medicine;

    private String dose;
    
}
