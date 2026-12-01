package isw.sigcapbackend.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ResumenDeudasPendientesResponseDTO {
    @Schema(description = "DNI del paciente consultado", example = "71234567")
    private String dniPaciente;
    @Schema(description = "Cantidad de deudas pendientes de pago", example = "1")
    private int cantidadPendientes;
    @Schema(description = "Suma total de deudas pendientes", example = "150.00")
    private BigDecimal totalPendiente;
    @Schema(description = "Detalle de deudas en estado POR_CANCELAR")
    private List<DeudaResponseDTO> deudas;
}
