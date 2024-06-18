package com.kevocodes.pnccontrollers.domain.entities;

import java.time.LocalDateTime;
import java.util.UUID;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import org.hibernate.validator.constraints.Length;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Entity
public class Prescription {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID idPrescription;

    @JsonIgnore
    @ManyToOne
    @JoinColumn(name = "id_appointment", nullable = false, foreignKey = @ForeignKey(name = "FK_PRESCRIPTION_APPOINTMENT"))
    private Appointment appointment;

    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", timezone = "UTC")
    @Column(nullable = false)
    private LocalDateTime prescriptionEndLocalDateTime;

    @Column(nullable = false)
    @Length(min = 2, max = 40)
    private String medicine;

    @Column(nullable = false)
    @Length(min = 4, max = 50)
    private String dose;
}
