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
public class MedicoResponseDTO {
    @Schema(description = "ID del medico o psicologo", example = "1")
    private Long idMedico;
    @Schema(description = "DNI del psicologo", example = "40123456")
    private String dni;
    @Schema(description = "Nombres del psicologo", example = "Adriel")
    private String nombres;
    @Schema(description = "Apellidos del psicologo", example = "Mendoza")
    private String apellidos;
    @Schema(description = "Nombre completo del psicologo", example = "Adriel Mendoza")
    private String nombreCompleto;
    @Schema(description = "Telefono de contacto", example = "987654321")
    private String telefono;
    @Schema(description = "ID de la especialidad psicologica", example = "1")
    private Long idEspecialidad;
    @Schema(description = "Nombre de la especialidad psicologica", example = "Ansiedad y Estres")
    private String especialidadNombre;
}
