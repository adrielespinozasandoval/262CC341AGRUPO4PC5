package isw.sigcapbackend.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class EspecialidadResponseDTO {
    private Long idEspecialidad;
    private String nombre;
    private String descripcion;
    private BigDecimal tarifaBase;
}
