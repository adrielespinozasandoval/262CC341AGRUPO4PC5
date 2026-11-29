package isw.sigcapbackend.dto.response;

import isw.sigcapbackend.model.enums.EstadoCita;
import isw.sigcapbackend.model.enums.EstadoDeuda;
import isw.sigcapbackend.model.enums.MetodoPago;
import isw.sigcapbackend.model.enums.TipoComprobante;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ComprobanteResponseDTO {
    private Long numComprobante;
    private String serieCorrelativo;
    private TipoComprobante tipo;
    private String documentoCliente;
    private MetodoPago metodoPago;
    private LocalDate fechaEmision;
    private BigDecimal totalPagado;
    private BigDecimal montoRecibido;
    private BigDecimal vuelto;
    private Long idDeuda;
    private Long codigoCita;
    private EstadoDeuda estadoDeuda;
    private EstadoCita estadoCita;
    private String dniPaciente;
    private String nombrePaciente;
    private String concepto;
}