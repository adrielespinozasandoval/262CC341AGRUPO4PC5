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
public class ConsultorioResponseDTO {
    @Schema(description = "ID del consultorio", example = "1")
    private Long idConsultorio;
    @Schema(description = "Numero de consultorio", example = "3")
    private Integer numero;
    @Schema(description = "Piso donde se ubica el consultorio", example = "2")
    private Integer piso;
    @Schema(description = "Etiqueta legible de ubicacion", example = "Consultorio 3 - Piso 2")
    private String ubicacion;
}
