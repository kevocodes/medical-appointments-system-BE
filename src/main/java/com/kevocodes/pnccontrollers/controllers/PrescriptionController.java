package com.kevocodes.pnccontrollers.controllers;

import com.kevocodes.pnccontrollers.domain.dtos.GeneralResponse;
import com.kevocodes.pnccontrollers.domain.dtos.PrescriptionDTO;
import com.kevocodes.pnccontrollers.domain.entities.Prescription;
import com.kevocodes.pnccontrollers.services.PrescriptionService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/prescription")
@RequiredArgsConstructor
public class PrescriptionController {

    private final PrescriptionService service;

    @Qualifier("defaultMapper")
    private final ModelMapper modelMapper;

    @PreAuthorize("hasAnyRole('DOCTOR')")
    @PostMapping("/create")
    public ResponseEntity<GeneralResponse> createPrescription(@RequestBody @Valid PrescriptionDTO obj) throws  Exception{

        service.createPrescription(modelMapper.map(obj, Prescription.class));

        return GeneralResponse.builder().message("Success").build();
    }
}
