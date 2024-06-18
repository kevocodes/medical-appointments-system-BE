package com.kevocodes.pnccontrollers.repositories;

import com.kevocodes.pnccontrollers.domain.entities.User;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.repository.JpaRepository;
import com.kevocodes.pnccontrollers.domain.entities.Record;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

public interface RecordRepository extends JpaRepository<Record, UUID> {
    List<Record> findByPatient(User patient, Sort sort);
    List<Record> findByPatientAndRecordDateTimeBetween(User patient, LocalDateTime startDateTime, LocalDateTime endDateTime, Sort sort);
    List<Record> findByPatientAndRecordDateTimeGreaterThanEqual(User patient, LocalDateTime startDateTime, Sort sort);
    List<Record> findByPatientAndRecordDateTimeLessThanEqual(User patient, LocalDateTime endDateTime, Sort sort);
    List<Record> findByPatient(User patient);
}
