package isw.sigcapbackend.mapper;

import isw.sigcapbackend.dto.response.ComprobanteResponseDTO;
import isw.sigcapbackend.model.Cita;
import isw.sigcapbackend.model.Comprobante;
import isw.sigcapbackend.model.Deuda;
import isw.sigcapbackend.model.Paciente;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

@Component
public class ComprobanteMapper {

    public ComprobanteResponseDTO toDTO(Comprobante comprobante, BigDecimal montoRecibido, BigDecimal vuelto) {
        if (comprobante == null) {
            return null;
        }
        Deuda deuda = comprobante.getDeuda();
        Cita cita = deuda.getCita();
        Paciente paciente = cita.getPaciente();

        return ComprobanteResponseDTO.builder()
                .numComprobante(comprobante.getNumComprobante())
                .serieCorrelativo(comprobante.getSerieCorrelativo())
                .tipo(comprobante.getTipo())
                .documentoCliente(comprobante.getDocumentoCliente())
                .metodoPago(comprobante.getMetodoPago())
                .fechaEmision(comprobante.getFechaEmision())
                .totalPagado(comprobante.getTotalPagado())
                .montoRecibido(montoRecibido != null ? montoRecibido : comprobante.getTotalPagado())
                .vuelto(vuelto != null ? vuelto : BigDecimal.ZERO)
                .idDeuda(deuda.getIdDeuda())
                .codigoCita(cita.getCodigoCita())
                .estadoDeuda(deuda.getEstadoActual())
                .estadoCita(cita.getEstadoActual())
                .dniPaciente(paciente.getDni())
                .nombrePaciente(paciente.getNombreCompleto())
                .concepto(deuda.getConcepto())
                .build();
    }

    public ComprobanteResponseDTO toDTO(Comprobante comprobante) {
        return toDTO(comprobante, comprobante != null ? comprobante.getTotalPagado() : null, BigDecimal.ZERO);
    }
}