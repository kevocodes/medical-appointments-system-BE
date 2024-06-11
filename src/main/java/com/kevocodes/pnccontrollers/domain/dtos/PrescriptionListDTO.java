package com.kevocodes.pnccontrollers.domain.dtos;

import com.fasterxml.jackson.annotation.JsonBackReference;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.UUID;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class PrescriptionListDTO {
    private UUID idPrescription;

    @NotNull
    @NotBlank
    @NotEmpty
    private String dose;

    @NotNull
    @NotBlank
    @NotEmpty
    private String medicine;

    @NotNull
    private LocalDateTime prescriptionEndLocalDateTime;

    @JsonBackReference
    private AppointmentSolicitudeDTO prescription;


}
