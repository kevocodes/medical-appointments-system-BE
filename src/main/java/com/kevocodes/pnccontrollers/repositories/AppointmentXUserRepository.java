package com.kevocodes.pnccontrollers.repositories;
import java.util.UUID;
import java.util.List;
import java.time.LocalDate;

import com.kevocodes.pnccontrollers.domain.entities.AppointmentXUser;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface AppointmentXUserRepository extends JpaRepository<AppointmentXUser, UUID>{

    @Query("SELECT axu FROM AppointmentXUser axu WHERE axu.user.id = :userId")
    List<AppointmentXUser> findAllByDoctorId(@Param("userId")UUID doctorId);

    @Query("SELECT axu FROM AppointmentXUser axu WHERE axu.user.idUser = :doctorId AND FUNCTION('DATE',axu.appointment.appointmentRealizationDateTime) = :localDate ")
    List<AppointmentXUser> findAllByDoctorAndDay(@Param("localDate")UUID doctorId, @Param("localDate") LocalDate localDate);


    @Query("SELECT axu FROM AppointmentXUser axu WHERE axu.appointment.idAppointment = :idAppointment")
    List<AppointmentXUser> findAllByAppointmentId(@Param("idAppointment")UUID idAppointment);
}
