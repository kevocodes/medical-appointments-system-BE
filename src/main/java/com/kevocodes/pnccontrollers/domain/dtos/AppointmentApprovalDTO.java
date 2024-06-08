package com.kevocodes.pnccontrollers.domain.dtos;

import com.fasterxml.jackson.annotation.JsonManagedReference;
import com.kevocodes.pnccontrollers.domain.entities.User;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.cglib.core.Local;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class AppointmentApprovalDTO {

    private UUID idAppointment;

    @NotNull
    private String status;

    @NotNull
    private LocalDateTime appointmentRealizationDateTime;

    @NotNull
    private LocalDateTime appointmentEstimatedEndDateTime;

    @JsonManagedReference
    private List<AppointmentXUserDTO> appointmentDetails;

}
