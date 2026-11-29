package isw.sigcapbackend.mapper;

import isw.sigcapbackend.dto.response.DeudaResponseDTO;
import isw.sigcapbackend.model.Cita;
import isw.sigcapbackend.model.Deuda;
import isw.sigcapbackend.model.Paciente;
import org.springframework.stereotype.Component;

@Component
public class DeudaMapper {

    public DeudaResponseDTO toDTO(Deuda deuda) {
        if (deuda == null) {
            return null;
        }
        Cita cita = deuda.getCita();
        Paciente paciente = cita.getPaciente();

        return DeudaResponseDTO.builder()
                .idDeuda(deuda.getIdDeuda())
                .codigoCita(cita.getCodigoCita())
                .dniPaciente(paciente.getDni())
                .nombrePaciente(paciente.getNombreCompleto())
                .concepto(deuda.getConcepto())
                .subtotal(deuda.getSubtotal())
                .igv(deuda.getIgv())
                .montoTotal(deuda.getMontoTotal())
                .estadoActual(deuda.getEstadoActual())
                .build();
    }
}
