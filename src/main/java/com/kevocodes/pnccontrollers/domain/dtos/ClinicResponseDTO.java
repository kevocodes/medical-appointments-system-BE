package com.kevocodes.pnccontrollers.domain.dtos;

import java.util.UUID;
import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ClinicResponseDTO {

    private UUID idAppointment;

    private List<String> doctors;

    private List<RecordDTO> record;
    
}
