package com.kevocodes.pnccontrollers.domain.entities;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.UUID;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import org.hibernate.validator.constraints.Length;

@Data
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
@Entity
public class Appointment {
    @Id
    @EqualsAndHashCode.Include
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID idAppointment;

    @ManyToOne
    @JoinColumn(name = "id_user", foreignKey = @ForeignKey(name = "FK_APPOINTMENT_USER"))
    private User user;

    @JsonIgnore
    @Column(nullable = true)
    @OneToMany(mappedBy = "appointment", cascade = CascadeType.MERGE, fetch = FetchType.LAZY)
    List<AppointmentXUser> appointmentDetails;

    @Column(nullable = false)
    @Length(min = 2, max =  9999)
    private String reason;

    @Column(nullable = false)
    private String status;

    @OneToMany(mappedBy = "appointment", cascade = CascadeType.MERGE)
    List<Prescription> appointmentPrescriptions;

    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", timezone = "UTC")
    @Column(nullable = false)
    private LocalDateTime appointmentRequestDateTime;

    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", timezone = "UTC")
    @Column(nullable = true)
    private LocalDateTime appointmentEstimatedEndDateTime;

    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", timezone = "UTC")
    @Column(nullable = true)
    private LocalDateTime appointmentRealizationDateTime;

    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", timezone = "UTC")
    private LocalDateTime appointmentEndDateTime;

}
