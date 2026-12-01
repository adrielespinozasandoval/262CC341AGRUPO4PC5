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
public class PacienteResponseDTO {
    @Schema(description = "ID unico del paciente", example = "3")
    private Long idPaciente;
    @Schema(description = "DNI de 8 digitos del paciente", example = "71234567")
    private String dni;
    @Schema(description = "Nombres del paciente", example = "Juan")
    private String nombres;
    @Schema(description = "Apellidos del paciente", example = "Perez")
    private String apellidos;
    @Schema(description = "Nombre completo del paciente", example = "Juan Perez")
    private String nombreCompleto;
    @Schema(description = "Telefono de contacto del paciente", example = "999000111")
    private String telefono;
}
