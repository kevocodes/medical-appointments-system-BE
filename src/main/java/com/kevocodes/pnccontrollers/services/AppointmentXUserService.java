package com.kevocodes.pnccontrollers.services;

import java.util.List;
import java.util.UUID;

import com.kevocodes.pnccontrollers.domain.entities.AppointmentXUser;

public interface AppointmentXUserService {
    void create(AppointmentXUser aux);
    List<AppointmentXUser> readAllApointmentsForDoctors(UUID id);
    List<AppointmentXUser> readAllByAppointmentId(UUID id);
}
