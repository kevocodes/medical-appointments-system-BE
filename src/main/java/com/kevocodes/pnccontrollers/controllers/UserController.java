package com.kevocodes.pnccontrollers.controllers;

import com.kevocodes.pnccontrollers.domain.dtos.*;
import com.kevocodes.pnccontrollers.domain.entities.User;
import com.kevocodes.pnccontrollers.services.DoctorAvailabilityService;
import com.kevocodes.pnccontrollers.services.RecordService;
import com.kevocodes.pnccontrollers.services.UserService;
import jakarta.validation.Valid;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@RestController
@CrossOrigin
@RequestMapping("/api/users")
public class UserController {
    private final UserService userService;
    private final RecordService recordService;
    private final DoctorAvailabilityService doctorAvailabilityService;

    public UserController(UserService userService, RecordService recordService, DoctorAvailabilityService doctorAvailabilityService) {
        this.userService = userService;
        this.recordService = recordService;
        this.doctorAvailabilityService = doctorAvailabilityService;
    }

    @GetMapping("/whoami")
    public ResponseEntity<GeneralResponse> whoami(@AuthenticationPrincipal User user) {
        User verifiedUser = userService.findById(user.getIdUser());

        if (verifiedUser == null) {
            return GeneralResponse.builder()
                    .message("Unauthorized")
                    .status(HttpStatus.UNAUTHORIZED)
                    .build();
        }

        return GeneralResponse.builder()
                .data(user)
                .build();
    }

    @PreAuthorize("hasAnyRole('SYSADMIN')")
    @GetMapping("/")
    public ResponseEntity<GeneralResponse> findAll() {
        List<User> users = userService.findAll();

        return GeneralResponse.builder()
                .data(users)
                .message("List of users!")
                .build();
    }

    @PreAuthorize("hasAnyRole('SYSADMIN')")
    @GetMapping("/{id}")
    public ResponseEntity<GeneralResponse> findById(@PathVariable UUID id) {
        User user = userService.findById(id);

        if (user == null) {
            return GeneralResponse.builder()
                    .message("User not found!")
                    .status(HttpStatus.NOT_FOUND)
                    .build();
        }

        return GeneralResponse.builder()
                .data(user)
                .message("User found!")
                .build();
    }

    @PreAuthorize("hasAnyRole('SYSADMIN')")
    @DeleteMapping("/{id}")
    public ResponseEntity<GeneralResponse> delete(@PathVariable UUID id) {
        User user = userService.findById(id);

        if (user == null) {
            return  GeneralResponse.builder()
                    .status(HttpStatus.NOT_FOUND)
                    .build();
        };

        userService.deleteUser(user);

        return GeneralResponse.builder()
                .message("User deactivated!")
                .build();
    }

    @PreAuthorize("hasAnyRole('DOCTOR', 'ASSISTANT')")
    @PostMapping("/record")
    public ResponseEntity<GeneralResponse> createRecord(@RequestBody @Valid RecordDTO info) {
        User user = userService.findByIdentifier(info.getIdentifier());

        if (user == null) {
            return GeneralResponse.builder()
                    .status(HttpStatus.NOT_FOUND)
                    .message("User not found")
                    .build();
        }

        if (user.getRoles().stream().noneMatch(r -> r.getId().equals("PATN"))) {
            return GeneralResponse.builder()
                    .status(HttpStatus.BAD_REQUEST)
                    .message("User is not a patient")
                    .build();
        }

        userService.createRecord(user, info.getReason());

        return GeneralResponse.builder()
                .message("Record created!")
                .status(HttpStatus.CREATED)
                .build();
    }

    @PreAuthorize("hasAnyRole('PATIENT')")
    @GetMapping("/record")
    public ResponseEntity<GeneralResponse> getRecords(
            @AuthenticationPrincipal User user,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endDate) {

        if (startDate != null && endDate != null) {
            if (startDate.isAfter(endDate)) {
                return GeneralResponse.builder()
                        .message("Start date must be before end date")
                        .status(HttpStatus.BAD_REQUEST)
                        .build();
            }
        }

        return GeneralResponse.builder()
                .message("Records")
                .data(userService.findRecordsByDateRangeAndUser(user, startDate, endDate))
                .build();
    }

    @PreAuthorize("hasAnyRole('DOCTOR')")
    @GetMapping("/record/{userId}")
    public ResponseEntity<GeneralResponse> getpatientRecords(@PathVariable UUID userId) {
        User user = userService.findById(userId);

        if (user == null) {
            return GeneralResponse.builder()
                    .status(HttpStatus.NOT_FOUND)
                    .message("User not found")
                    .build();
        }

        return GeneralResponse.builder()
                .data(recordService.getAllRecordByUserId(user))
                .build();
    }

    @PreAuthorize("hasAnyRole('DOCTOR', 'ASSISTANT')")
    @GetMapping("/patients")
    public ResponseEntity<GeneralResponse> getPatientsResponse() {
        List<User> users = userService.findAll();

        List<User> patients = users.stream()
                .filter(u -> u.getRoles().stream().anyMatch(r -> r.getId().equals("PATN")))
                .toList();

        return GeneralResponse.builder()
                .data(patients)
                .build();
    }

    @PreAuthorize("hasAnyRole('ASSISTANT')")
    @GetMapping("/doctors-available")
    public ResponseEntity<GeneralResponse> getDoctorsResponse(
            @RequestParam() @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startDate,
            @RequestParam() @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endDate
    ) {
        List<User> doctors = doctorAvailabilityService.getAvailableDoctors(startDate, endDate);

        return GeneralResponse.builder()
                .data(doctors)
                .build();
    }


    @PreAuthorize("hasAnyRole('SYSADMIN')")
    @GetMapping("/doctors-and-assistants")
    public ResponseEntity<GeneralResponse> getDoctorsAndAssistantsResponse() {
        List<User> users = userService.getDoctorsAndAssistants();

        return GeneralResponse.builder()
                .data(users)
                .build();
    }

    @PreAuthorize("hasAnyRole('SYSADMIN')")
    @PostMapping("/create-doctor-or-assistant")
    public ResponseEntity<GeneralResponse> createDoctorOrAssistant(@RequestBody @Valid CreateDoctorOrAssistantDTO info) {
        User user = userService.findByUsernameOrEmail(info.getUsername(), info.getEmail());

        if (user != null) {
            return GeneralResponse.builder()
                    .status(HttpStatus.CONFLICT)
                    .message("User already exists")
                    .build();
        }

        userService.createDoctorOrAssistant(info);

        return GeneralResponse.builder()
                .status(HttpStatus.CREATED)
                .message("Doctor or assistant created successfully")
                .build();
    }

    // WITHOUT USE ENDPOINTS
    @PutMapping("/{id}")
    public ResponseEntity<GeneralResponse> updateUserInfo(@PathVariable UUID id, @RequestBody @Valid UpdateUserInfoDTO info) {
        // Verify if user exists
        User user = userService.findById(id);

        if (user == null) {
            return GeneralResponse.builder()
                    .status(HttpStatus.NOT_FOUND)
                    .build();
        }

        // Validate if the new email is already exists
        User userByEmail = userService.findByIdentifier(info.getEmail());
        if (userByEmail != null && !userByEmail.getIdUser().equals(id)) {
            return GeneralResponse.builder()
                    .message("Email already exists")
                    .status(HttpStatus.CONFLICT)
                    .build();
        }

        // Validate if the new username already exists
        User userByUsername = userService.findByIdentifier(info.getUsername());
        if (userByUsername != null && !userByUsername.getIdUser().equals(id)) {
            return GeneralResponse.builder()
                    .message("Username already exists")
                    .status(HttpStatus.CONFLICT)
                    .build();
        }

        // If the new information is correct, update it
        userService.updateUserInfo(user, info);

        return GeneralResponse.builder()
                .message("User information updated!")
                .build();
    }

    @PatchMapping("/change-password/{id}")
    public ResponseEntity<GeneralResponse> changePassword(@PathVariable UUID id, @RequestBody @Valid ChangeUserPasswordDTO info) {
        User user = userService.findById(id);

        if (user == null) {
            return  GeneralResponse.builder()
                    .status(HttpStatus.NOT_FOUND)
                    .build();
        };

        if (!user.getPassword().equals(info.getOldPassword())) {
            return  GeneralResponse.builder()
                    .status(HttpStatus.NOT_FOUND)
                    .build();
        }

        userService.changePassword(user, info.getNewPassword());

        return GeneralResponse.builder()
                .message("Password changed!")
                .build();
    }
}
