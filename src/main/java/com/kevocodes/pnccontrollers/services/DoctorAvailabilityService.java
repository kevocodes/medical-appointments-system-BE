package com.kevocodes.pnccontrollers.services;

import com.kevocodes.pnccontrollers.domain.entities.User;

import java.time.LocalDateTime;
import java.util.List;

public interface DoctorAvailabilityService {
    List<User> getAvailableDoctors(LocalDateTime startTime, LocalDateTime endTime);
}
