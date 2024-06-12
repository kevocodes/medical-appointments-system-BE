package com.kevocodes.pnccontrollers.domain.dtos;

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
public class AppointmentFinishDTO {

    @NotNull
    private UUID idAppointment;

    @NotNull
    private LocalDateTime appointmentEndDateTime;
}
