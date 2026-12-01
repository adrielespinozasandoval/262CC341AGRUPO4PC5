package isw.sigcapbackend.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;
import isw.sigcapbackend.model.enums.EstadoDeuda;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DeudaResponseDTO {
    @Schema(description = "ID unico de la deuda generada", example = "1")
    private Long idDeuda;
    @Schema(description = "Codigo de la cita asociada", example = "1")
    private Long codigoCita;
    @Schema(description = "DNI del paciente", example = "71234567")
    private String dniPaciente;
    @Schema(description = "Nombre completo del paciente", example = "Juan Perez")
    private String nombrePaciente;
    @Schema(description = "Concepto detallado de la deuda", example = "Consulta Psicologica - Ansiedad y Estres (Tarifa NORMAL) - Cita #1")
    private String concepto;
    @Schema(description = "Subtotal sin IGV", example = "127.12")
    private BigDecimal subtotal;
    @Schema(description = "Impuesto General a las Ventas (18%)", example = "22.88")
    private BigDecimal igv;
    @Schema(description = "Monto total a pagar (subtotal + IGV)", example = "150.00")
    private BigDecimal montoTotal;
    @Schema(description = "Estado actual de la deuda", example = "POR_CANCELAR")
    private EstadoDeuda estadoActual;
}
