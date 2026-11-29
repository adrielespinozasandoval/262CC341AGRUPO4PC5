package isw.sigcapbackend.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MedicoResponseDTO {
    private Long idMedico;
    private String dni;
    private String nombres;
    private String apellidos;
    private String nombreCompleto;
    private String telefono;
    private Long idEspecialidad;
    private String especialidadNombre;
}
