package com.juridique.platform.repository;

import com.juridique.platform.model.Appointment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

/**
 * ===================================================================
 * CHAPITRE 6 : SPRING DATA JPA (REPOSITORIES)
 * ===================================================================
 */
@Repository
public interface AppointmentRepository extends JpaRepository<Appointment, Long> {

    // Liste les rendez-vous pris par un client spécifique
    List<Appointment> findByClientId(Long clientId);

    // Liste les rendez-vous programmés pour un avocat spécifique
    List<Appointment> findByLawyerId(Long lawyerId);

    // Liste les rendez-vous triés pour un client du plus récent au plus ancien
    List<Appointment> findByClientIdOrderByAppointmentDateDesc(Long clientId);

    // Liste les rendez-vous triés pour un avocat du plus récent au plus ancien
    List<Appointment> findByLawyerIdOrderByAppointmentDateDesc(Long lawyerId);
}
