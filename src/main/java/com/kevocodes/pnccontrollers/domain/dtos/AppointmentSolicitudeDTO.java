package com.kevocodes.pnccontrollers.domain.dtos;

import com.fasterxml.jackson.annotation.JsonManagedReference;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.persistence.Column;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.validator.constraints.Length;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class AppointmentSolicitudeDTO {
    
    private UUID idAppointment;

    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    private UUID idUser;

    private String status;

    @JsonManagedReference
    private List<PrescriptionListDTO> appointmentPrescriptions;

    @NotNull
    @Length(min = 2, max = 9999)
    private String reason;

    private LocalDateTime appointmentRealizationDateTime;

    private LocalDateTime appointmentRequestDateTime;

    private LocalDateTime appointmentEndDateTime;
}
