package isw.sigcapbackend.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ConsultorioResponseDTO {
    private Long idConsultorio;
    private Integer numero;
    private Integer piso;
    private String ubicacion;
}
