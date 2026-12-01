package isw.sigcapbackend.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;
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
    @Schema(description = "ID de la especialidad psicologica", example = "1")
    private Long idEspecialidad;
    @Schema(description = "Nombre de la especialidad", example = "Ansiedad y Estres")
    private String nombre;
    @Schema(description = "Descripcion del servicio terapeutico", example = "Terapia cognitivo-conductual")
    private String descripcion;
    @Schema(description = "Tarifa base sin IGV", example = "127.12")
    private BigDecimal tarifaBase;
}
