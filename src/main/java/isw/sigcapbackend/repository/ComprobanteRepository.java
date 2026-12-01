package isw.sigcapbackend.repository;

import isw.sigcapbackend.model.Comprobante;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ComprobanteRepository extends JpaRepository<Comprobante, Long> {

    boolean existsByDeudaIdDeuda(Long idDeuda);

    @Query("""
            SELECT comp FROM Comprobante comp
            JOIN FETCH comp.deuda d
            JOIN FETCH d.cita c
            JOIN FETCH c.paciente p
            WHERE comp.numComprobante = :numComprobante
            """)
    Optional<Comprobante> findByIdWithDetalle(@Param("numComprobante") Long numComprobante);

    @Query("""
            SELECT comp FROM Comprobante comp
            JOIN FETCH comp.deuda d
            JOIN FETCH d.cita c
            JOIN FETCH c.paciente p
            WHERE d.idDeuda = :idDeuda
            """)
    Optional<Comprobante> findByDeudaIdDeuda(@Param("idDeuda") Long idDeuda);

    @Query("""
            SELECT comp FROM Comprobante comp
            JOIN FETCH comp.deuda d
            JOIN FETCH d.cita c
            JOIN FETCH c.paciente p
            ORDER BY comp.numComprobante DESC
            """)
    List<Comprobante> findAllWithDetalle();

    @Query("""
            SELECT comp FROM Comprobante comp
            JOIN FETCH comp.deuda d
            JOIN FETCH d.cita c
            JOIN FETCH c.paciente p
            WHERE p.dni = :dni
            ORDER BY comp.numComprobante DESC
            """)
    List<Comprobante> findByPacienteDni(@Param("dni") String dni);
}