package com.kevocodes.pnccontrollers.repositories;

import java.util.UUID;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.kevocodes.pnccontrollers.domain.entities.Prescription;


public interface PrescriptionRepository extends JpaRepository<Prescription, UUID>{

    @Query("SELECT pctn FROM Prescription pctn WHERE pctn.appointment.user.idUser = :idUser")
    List<Prescription> getPrescriptionsByUserId(@Param("idUser") UUID idUser);
    
}
