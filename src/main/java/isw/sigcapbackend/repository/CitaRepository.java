package isw.sigcapbackend.repository;

import isw.sigcapbackend.model.Cita;
import isw.sigcapbackend.model.enums.EstadoCita;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface CitaRepository extends JpaRepository<Cita, Long> {

    List<Cita> findByMedicoIdPersonaAndFechaCitaAndEstadoActualNot(
            Long idMedico, LocalDate fechaCita, EstadoCita estadoExcluido);

    List<Cita> findByHorarioMedicoConsultorioIdConsultorioAndFechaCitaAndEstadoActualNot(
            Long idConsultorio, LocalDate fechaCita, EstadoCita estadoExcluido);

    List<Cita> findByPacienteIdPersonaAndFechaCitaAndEstadoActualNot(
            Long idPaciente, LocalDate fechaCita, EstadoCita estadoExcluido);

    List<Cita> findByFechaCitaAndEstadoActualNot(LocalDate fechaCita, EstadoCita estadoExcluido);

    boolean existsByPacienteIdPersona(Long idPaciente);

    @Query("""
            SELECT c FROM Cita c
            JOIN FETCH c.paciente p
            JOIN FETCH c.medico m
            JOIN FETCH m.especialidad e
            JOIN FETCH c.horarioMedico h
            JOIN FETCH h.consultorio co
            JOIN FETCH co.sede s
            ORDER BY c.fechaCita DESC, c.horaInicio DESC
            """)
    List<Cita> findAllConDetalles();

    @Query("""
            SELECT c FROM Cita c
            JOIN FETCH c.paciente p
            JOIN FETCH c.medico m
            JOIN FETCH m.especialidad e
            JOIN FETCH c.horarioMedico h
            JOIN FETCH h.consultorio co
            JOIN FETCH co.sede s
            WHERE c.codigoCita = :codigoCita
            """)
    Optional<Cita> findByCodigoCitaConDetalles(@Param("codigoCita") Long codigoCita);

    @Query("""
            SELECT c FROM Cita c
            JOIN FETCH c.paciente p
            JOIN FETCH c.medico m
            JOIN FETCH m.especialidad e
            JOIN FETCH c.horarioMedico h
            JOIN FETCH h.consultorio co
            JOIN FETCH co.sede s
            WHERE c.estadoActual = :estado
            ORDER BY c.fechaCita ASC, c.horaInicio ASC
            """)
    List<Cita> findByEstadoActualConDetalles(@Param("estado") EstadoCita estado);

    @Query("""
            SELECT c FROM Cita c
            JOIN FETCH c.paciente p
            JOIN FETCH c.medico m
            JOIN FETCH m.especialidad e
            JOIN FETCH c.horarioMedico h
            JOIN FETCH h.consultorio co
            JOIN FETCH co.sede s
            WHERE p.dni = :dni
            ORDER BY c.fechaCita DESC, c.horaInicio DESC
            """)
    List<Cita> findByPacienteDniOrderByFechaCitaDescHoraInicioDesc(@Param("dni") String dni);
}
