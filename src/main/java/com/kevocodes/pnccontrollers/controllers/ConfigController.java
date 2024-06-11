package com.kevocodes.pnccontrollers.controllers;

import com.kevocodes.pnccontrollers.domain.dtos.ChangeRolesDTO;
import com.kevocodes.pnccontrollers.domain.dtos.GeneralResponse;
import com.kevocodes.pnccontrollers.domain.entities.User;
import com.kevocodes.pnccontrollers.services.UserService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/config")
public class ConfigController {
    private final UserService userService;

    public ConfigController(UserService userService) {
        this.userService = userService;
    }

    @PreAuthorize("hasAnyRole('SYSADMIN')")
    @PostMapping("/user-role")
    public ResponseEntity<GeneralResponse> changeRoles(@RequestBody @Valid ChangeRolesDTO info) {
        User user = userService.findByIdentifier(info.getIdentifier());

        if (user == null) {
            return GeneralResponse.builder()
                    .status(HttpStatus.NOT_FOUND)
                    .build();
        }

        userService.changeRoles(user, info.getRoles());

        return GeneralResponse.builder()
                .message("Roles changed")
                .build();
    }
}
