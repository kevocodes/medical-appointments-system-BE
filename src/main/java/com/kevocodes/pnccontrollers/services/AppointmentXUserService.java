package com.kevocodes.pnccontrollers.services;

import java.util.List;
import java.util.UUID;
import java.time.LocalDate;


import com.kevocodes.pnccontrollers.domain.entities.AppointmentXUser;

public interface AppointmentXUserService {
    void create(AppointmentXUser aux);
    boolean readAllApointmentsForDoctors(UUID id);

    List<AppointmentXUser> getAllAppointmentsForDoctorByDate(UUID doctorId, LocalDate localDate);

    List<AppointmentXUser> getAllByAppointmentId(UUID appointmentId);
}
