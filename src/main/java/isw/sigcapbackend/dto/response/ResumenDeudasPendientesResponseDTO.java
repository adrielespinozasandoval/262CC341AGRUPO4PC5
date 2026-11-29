package isw.sigcapbackend.dto.response;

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
    private String dniPaciente;
    private int cantidadPendientes;
    private BigDecimal totalPendiente;
    private List<DeudaResponseDTO> deudas;
}