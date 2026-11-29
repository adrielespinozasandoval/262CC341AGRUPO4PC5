package isw.sigcapbackend.repository;

import isw.sigcapbackend.model.Medico;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface MedicoRepository extends JpaRepository<Medico, Long> {

    @Query("SELECT m FROM Medico m JOIN FETCH m.especialidad ORDER BY m.apellidos, m.nombres")
    List<Medico> findAllConEspecialidad();

    @Query("SELECT m FROM Medico m JOIN FETCH m.especialidad WHERE m.especialidad.idEspecialidad = :idEspecialidad ORDER BY m.apellidos, m.nombres")
    List<Medico> findByEspecialidadIdEspecialidad(@Param("idEspecialidad") Long idEspecialidad);

    Optional<Medico> findByDni(String dni);
}
