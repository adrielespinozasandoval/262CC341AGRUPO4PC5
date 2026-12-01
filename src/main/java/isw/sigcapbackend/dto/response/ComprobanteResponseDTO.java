package isw.sigcapbackend.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;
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
    @Schema(description = "Numero identificador del comprobante", example = "1")
    private Long numComprobante;
    @Schema(description = "Serie y correlativo formateado", example = "B001-00000001")
    private String serieCorrelativo;
    @Schema(description = "Tipo de comprobante emitido", example = "BOLETA")
    private TipoComprobante tipo;
    @Schema(description = "DNI (Boleta) o RUC (Factura) del cliente", example = "71234567")
    private String documentoCliente;
    @Schema(description = "Metodo de pago utilizado", example = "EFECTIVO")
    private MetodoPago metodoPago;
    @Schema(description = "Fecha de emision del comprobante", example = "2026-12-01")
    private LocalDate fechaEmision;
    @Schema(description = "Total pagado registrado", example = "150.00")
    private BigDecimal totalPagado;
    @Schema(description = "Monto entregado en caja", example = "200.00")
    private BigDecimal montoRecibido;
    @Schema(description = "Vuelto entregado al paciente", example = "50.00")
    private BigDecimal vuelto;
    @Schema(description = "ID de la deuda cancelada", example = "1")
    private Long idDeuda;
    @Schema(description = "Codigo de la cita vinculada", example = "1")
    private Long codigoCita;
    @Schema(description = "Estado actualizado de la deuda", example = "CANCELADO")
    private EstadoDeuda estadoDeuda;
    @Schema(description = "Estado actualizado de la cita", example = "PAGADA")
    private EstadoCita estadoCita;
    @Schema(description = "DNI del paciente", example = "71234567")
    private String dniPaciente;
    @Schema(description = "Nombre completo del paciente", example = "Juan Perez")
    private String nombrePaciente;
    @Schema(description = "Concepto de la deuda cancelada", example = "Consulta Psicologica - Ansiedad y Estres - Cita #1")
    private String concepto;
}
