package com.kevocodes.pnccontrollers.services.implementations;

import com.kevocodes.pnccontrollers.domain.entities.AppointmentXUser;
import com.kevocodes.pnccontrollers.repositories.AppointmentXUserRepository;
import com.kevocodes.pnccontrollers.services.AppointmentXUserService;
import lombok.RequiredArgsConstructor;

import java.util.List;
import java.util.UUID;

import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AppointmentXUserServiceImplementation implements AppointmentXUserService {

    private final AppointmentXUserRepository repository;

    @Override
    public void create(AppointmentXUser aux) {
        repository.save(aux);
    }

    @Override
    public List<AppointmentXUser> readAllApointmentsForDoctors(UUID id) {
        return repository.findAllByDoctorId(id);
    }

    @Override
    public List<AppointmentXUser> readAllByAppointmentId(UUID id) {
        return repository.findAllByAppointmentId(id);
    }

    
}
