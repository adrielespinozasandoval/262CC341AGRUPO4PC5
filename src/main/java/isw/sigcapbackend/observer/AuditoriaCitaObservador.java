package isw.sigcapbackend.observer;

import isw.sigcapbackend.model.Cita;
import isw.sigcapbackend.model.Deuda;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

@Component
public class AuditoriaCitaObservador implements CitaObservador {

    private static final Logger logger = LoggerFactory.getLogger(AuditoriaCitaObservador.class);

    @Override
    public void actualizar(Cita cita, Deuda deuda) {
        logger.info("[AUDITORIA CUS 2.1] Cita #{} registrada | Paciente DNI={} ({}) | Medico={} | Fecha={} {} | Deuda #{}={} ({})",
                cita.getCodigoCita(),
                cita.getPaciente().getDni(),
                cita.getPaciente().getNombreCompleto(),
                cita.getMedico().getNombreCompleto(),
                cita.getFechaCita(),
                cita.getHoraInicio(),
                deuda.getIdDeuda(),
                deuda.getMontoTotal(),
                deuda.getEstadoActual());
    }
}
