package isw.sigcapbackend.repository;

import isw.sigcapbackend.model.Persona;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface PersonaRepository extends JpaRepository<Persona, Long> {

    boolean existsByDni(String dni);

    boolean existsByDniAndIdPersonaNot(String dni, Long idPersona);
}
