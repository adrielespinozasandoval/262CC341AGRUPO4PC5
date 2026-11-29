package isw.sigcapbackend.observer;

import isw.sigcapbackend.model.Cita;
import isw.sigcapbackend.model.Deuda;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.util.Collections;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

@Component
public class NotificacionCitaObservador implements CitaObservador {

    private static final Logger logger = LoggerFactory.getLogger(NotificacionCitaObservador.class);
    private final List<String> historialNotificaciones = new CopyOnWriteArrayList<>();

    @Override
    public void actualizar(Cita cita, Deuda deuda) {
        String sede = cita.getHorarioMedico().getConsultorio().getSede().getNombre();
        String mensaje = String.format(
                "Cita #%d reservada en %s (%s) con %s para el %s a las %s. "
                        + "Pase a Caja a cancelar S/ %.2f (Deuda #%d - %s).",
                cita.getCodigoCita(),
                sede,
                cita.obtenerUbicacionConsultorio(),
                cita.getMedico().getNombreCompleto(),
                cita.getFechaCita(),
                cita.getHoraInicio(),
                deuda.getMontoTotal(),
                deuda.getIdDeuda(),
                deuda.getEstadoActual());
        historialNotificaciones.add(mensaje);
        logger.info("[NOTIFICACION PACIENTE] {}", mensaje);
    }

    public List<String> getHistorialNotificaciones() {
        return Collections.unmodifiableList(historialNotificaciones);
    }
}
