package isw.sigcapbackend.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SedeResponseDTO {
    private Long idSede;
    private String nombre;
    private String direccion;
    private String telefono;
    private List<ConsultorioResponseDTO> consultorios;
}
