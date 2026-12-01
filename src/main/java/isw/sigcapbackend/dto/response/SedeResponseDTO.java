package isw.sigcapbackend.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;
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
    @Schema(description = "ID de la sede", example = "1")
    private Long idSede;
    @Schema(description = "Nombre de la sede", example = "Sede Lima Centro")
    private String nombre;
    @Schema(description = "Direccion de la sede", example = "Av. Garcilaso 1240")
    private String direccion;
    @Schema(description = "Telefono de contacto de la sede", example = "01-3304500")
    private String telefono;
    @Schema(description = "Consultorios habilitados dentro de la sede")
    private List<ConsultorioResponseDTO> consultorios;
}
