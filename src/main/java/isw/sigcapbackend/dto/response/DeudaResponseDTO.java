package isw.sigcapbackend.dto.response;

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
    private Long idDeuda;
    private Long codigoCita;
    private String dniPaciente;
    private String nombrePaciente;
    private String concepto;
    private BigDecimal subtotal;
    private BigDecimal igv;
    private BigDecimal montoTotal;
    private EstadoDeuda estadoActual;
}
