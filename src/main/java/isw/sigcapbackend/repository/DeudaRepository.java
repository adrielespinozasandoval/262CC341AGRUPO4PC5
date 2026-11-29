package isw.sigcapbackend.repository;

import isw.sigcapbackend.model.Deuda;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface DeudaRepository extends JpaRepository<Deuda, Long> {

    @Query("""
            SELECT d FROM Deuda d
            JOIN FETCH d.cita c
            JOIN FETCH c.paciente p
            WHERE c.codigoCita = :codigoCita
            """)
    Optional<Deuda> findByCitaCodigoCita(@Param("codigoCita") Long codigoCita);

    @Query("""
            SELECT d FROM Deuda d
            JOIN FETCH d.cita c
            JOIN FETCH c.paciente p
            WHERE p.dni = :dni
            ORDER BY d.idDeuda DESC
            """)
    List<Deuda> findByCitaPacienteDni(@Param("dni") String dni);
    @Query("""
            SELECT d FROM Deuda d
            JOIN FETCH d.cita c
            JOIN FETCH c.paciente p
            WHERE d.idDeuda = :idDeuda
            """)
    Optional<Deuda> findByIdWithDetalle(@Param("idDeuda") Long idDeuda);
}
