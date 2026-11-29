package isw.sigcapbackend.repository;

import isw.sigcapbackend.model.HorarioMedico;
import isw.sigcapbackend.model.enums.DiaSemana;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface HorarioMedicoRepository extends JpaRepository<HorarioMedico, Long> {

    @Query("""
            SELECT h FROM HorarioMedico h
            JOIN FETCH h.medico m
            JOIN FETCH m.especialidad e
            JOIN FETCH h.consultorio c
            JOIN FETCH c.sede s
            WHERE h.disponible = true
              AND (:idEspecialidad IS NULL OR e.idEspecialidad = :idEspecialidad)
              AND (:idMedico IS NULL OR m.idPersona = :idMedico)
              AND (:idSede IS NULL OR s.idSede = :idSede)
              AND (:dia IS NULL OR h.dia = :dia)
            ORDER BY s.nombre, h.dia, h.horaInicio
            """)
    List<HorarioMedico> buscarHorariosDisponibles(
            @Param("idEspecialidad") Long idEspecialidad,
            @Param("idMedico") Long idMedico,
            @Param("idSede") Long idSede,
            @Param("dia") DiaSemana dia);

    @Query("""
            SELECT h FROM HorarioMedico h
            JOIN FETCH h.medico m
            JOIN FETCH m.especialidad e
            JOIN FETCH h.consultorio c
            JOIN FETCH c.sede s
            WHERE h.idHorario = :idHorario
            """)
    Optional<HorarioMedico> findByIdConDetalles(@Param("idHorario") Long idHorario);
}
