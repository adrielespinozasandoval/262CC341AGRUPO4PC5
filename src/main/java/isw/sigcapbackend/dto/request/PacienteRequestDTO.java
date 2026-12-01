package isw.sigcapbackend.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PacienteRequestDTO {

    @Schema(description = "DNI de 8 digitos del paciente", example = "74561234")
    @NotBlank(message = "El DNI es obligatorio.")
    @Pattern(regexp = "^\\d{8}$", message = "El DNI debe tener exactamente 8 digitos.")
    private String dni;

    @Schema(description = "Nombres del paciente", example = "Lucia")
    @NotBlank(message = "Los nombres son obligatorios.")
    @Size(max = 100, message = "Los nombres no pueden exceder los 100 caracteres.")
    private String nombres;

    @Schema(description = "Apellidos del paciente", example = "Ramirez Torres")
    @NotBlank(message = "Los apellidos son obligatorios.")
    @Size(max = 100, message = "Los apellidos no pueden exceder los 100 caracteres.")
    private String apellidos;

    @Schema(description = "Telefono de contacto del paciente", example = "987111222")
    @Size(max = 20, message = "El telefono no puede exceder los 20 caracteres.")
    private String telefono;
}
