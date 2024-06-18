package com.kevocodes.pnccontrollers.services.implementations;

import com.kevocodes.pnccontrollers.domain.entities.Appointment;
import com.kevocodes.pnccontrollers.domain.entities.AppointmentXUser;
import com.kevocodes.pnccontrollers.domain.entities.User;
import com.kevocodes.pnccontrollers.repositories.AppointmentXUserRepository;
import com.kevocodes.pnccontrollers.repositories.UserRepository;
import com.kevocodes.pnccontrollers.services.DoctorAvailabilityService;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
public class DoctorAvailabilityServiceImplementation implements DoctorAvailabilityService {
    private final AppointmentXUserRepository appointmentXUserRepository;
    private final UserRepository userRepository;

    public DoctorAvailabilityServiceImplementation(AppointmentXUserRepository appointmentXUserRepository, UserRepository userRepository) {
        this.appointmentXUserRepository = appointmentXUserRepository;
        this.userRepository = userRepository;
    }

    /**
     * Obtiene una lista de doctores disponibles en un rango de tiempo específico.
     *
     * @param startTime Hora de inicio del rango de tiempo
     * @param endTime Hora de fin del rango de tiempo
     * @return Lista de doctores disponibles
     */
    public List<User> getAvailableDoctors(LocalDateTime startTime, LocalDateTime endTime) {
        List<User> allDoctors = userRepository.findByRoles(List.of("doctor")); // obtiene todos los doctores

        return allDoctors.stream()
                .filter(doctor -> isDoctorAvailable(doctor.getIdUser(), startTime, endTime))
                .toList();
    }

    /**
     * Verifica si un doctor está disponible en un rango de tiempo específico.
     *
     * @param doctorId ID del doctor
     * @param startTime Hora de inicio de la nueva cita
     * @param endTime Hora de fin de la nueva cita
     * @return true si el doctor está disponible, false en caso contrario
     */
    private boolean isDoctorAvailable(UUID doctorId, LocalDateTime startTime, LocalDateTime endTime) {
        List<AppointmentXUser> appointments = appointmentXUserRepository.findAllByDoctorId(doctorId);

        for (AppointmentXUser appointmentXUser : appointments) {
            Appointment appointment = appointmentXUser.getAppointment();
            LocalDateTime existingStart = appointment.getAppointmentRealizationDateTime();
            LocalDateTime existingEnd = appointment.getAppointmentEstimatedEndDateTime();

            // Asegurarse de que hay al menos 15 minutos de descanso entre citas
            existingEnd = existingEnd.plusMinutes(15);
            existingStart = existingStart.minusMinutes(15);

            if (startTime.isBefore(existingEnd) && endTime.isAfter(existingStart)) {
                return false; // Existe una superposición, el doctor no está disponible
            }
        }

        return true; // No hay superposiciones, el doctor está disponible
    }


}
