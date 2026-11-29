package isw.sigcapbackend.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ResumenRegistroCitaResponseDTO {
    private CitaResponseDTO cita;
    private DeudaResponseDTO deuda;
    private String mensajeConfirmacion;
}
