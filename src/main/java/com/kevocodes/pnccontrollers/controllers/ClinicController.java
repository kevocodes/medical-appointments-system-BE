package com.kevocodes.pnccontrollers.controllers;

import java.util.List;
import java.util.UUID;
import java.time.LocalDate;
import java.util.ArrayList;

import com.kevocodes.pnccontrollers.domain.entities.Record;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import com.kevocodes.pnccontrollers.domain.dtos.*;
import com.kevocodes.pnccontrollers.domain.entities.*;
import com.kevocodes.pnccontrollers.services.*;
import com.kevocodes.pnccontrollers.utils.GetAuthenticatedUserNameHelper;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/clinic")
@RequiredArgsConstructor
@CrossOrigin
public class ClinicController {

    @Qualifier("defaultMapper")
    private final ModelMapper modelMapper;

    private final UserService userSerice;

    private final PrescriptionService prescriptionService;

    private final AppointmentXUserService axuService;

    private final RecordService recordService;

    @PreAuthorize("hasAnyRole('DOCTOR')")
    @GetMapping("/schedule")
    public ResponseEntity<GeneralResponse> getDoctorSchedule(@RequestParam("localDate") String localDate) {
        LocalDate _localDate = LocalDate.parse(localDate);

        User doctor = userSerice.findByIdentifier(GetAuthenticatedUserNameHelper.getUserName());

        List<AppointmentXUser> axuList = axuService.getAllAppointmentsForDoctorByDate(doctor.getIdUser(), _localDate);

        List<ClinicResponseDTO> clinicResponse = new ArrayList<>();

        for (AppointmentXUser axu : axuList) {
            List<String> doctorsNames = new ArrayList<>();

            List<AppointmentXUser> allAxuList = axuService
                    .getAllByAppointmentId(axu.getAppointment().getIdAppointment());
            ClinicResponseDTO clinicResponseDTO = new ClinicResponseDTO();
            clinicResponseDTO.setAppointment(axu.getAppointment());


            List<Record> records = recordService.getAllRecordByUserId(axu.getAppointment().getUser());


            clinicResponseDTO.setRecord(
                        records .stream()
                                .map(Record::getReason)
                                .toList()
                    );

            for (AppointmentXUser auxiliarAxu : allAxuList) {
                doctorsNames.add(auxiliarAxu.getUser().getUsername() + " - " + auxiliarAxu.getSpecialty().getSpecialtyName());
            }


            clinicResponseDTO.setDoctors(doctorsNames);
            clinicResponse.add(clinicResponseDTO);
        }

        return new GeneralResponse.Builder()
                .data(clinicResponse)
                .build();
    }

    @PreAuthorize("hasAnyRole('DOCTOR')")
    @GetMapping("/prescriptions/{user_id}")
    public ResponseEntity<GeneralResponse> getPrescriptionByUserId(@PathVariable("user_id") UUID idUser) {
        List<PrescriptionDTO> prescriptionList = prescriptionService
                .getPrescriptionByUserId(idUser)
                .stream()
                .map(a -> modelMapper.map(a, PrescriptionDTO.class))
                .toList();

        return new GeneralResponse.Builder()
                .data(prescriptionList)
                .build();
    }

    @PreAuthorize("hasAnyRole('DOCTOR')")
    @PostMapping("/prescriptions")
    public ResponseEntity<GeneralResponse> createPrescriptions(@RequestBody @Valid NewPrescriptionDTO object)
            throws Exception {

        for (DoseMedicineDTO auxObject : object.getDoseMedicineArray()) {
            PrescriptionDTO prescriptionDTO = new PrescriptionDTO();

            prescriptionDTO.setDose(auxObject.getDose());
            prescriptionDTO.setMedicine(auxObject.getMedicine());
            prescriptionDTO.setIdAppointment(object.getIdAppointment());
            prescriptionDTO.setPrescriptionEndLocalDateTime(auxObject.getPrescriptionEndLocalDateTime());

            prescriptionService.createPrescription(modelMapper.map(prescriptionDTO, Prescription.class));
        }

        return new GeneralResponse.Builder()
                .message("All prescription has been created")
                .build();
    }
}