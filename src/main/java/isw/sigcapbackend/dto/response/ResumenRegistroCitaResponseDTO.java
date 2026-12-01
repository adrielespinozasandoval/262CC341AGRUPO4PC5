package isw.sigcapbackend.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ResumenRegistroCitaResponseDTO {
    @Schema(description = "Detalle de la cita medica registrada, reprogramada o cancelada")
    private CitaResponseDTO cita;
    @Schema(description = "Detalle de la deuda asociada generada, recalculada o anulada")
    private DeudaResponseDTO deuda;
    @Schema(description = "Mensaje resumen de confirmacion de la operacion")
    private String mensajeConfirmacion;
}
