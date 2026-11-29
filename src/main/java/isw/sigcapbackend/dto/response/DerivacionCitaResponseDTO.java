package isw.sigcapbackend.dto.response;

import isw.sigcapbackend.model.enums.EstadoCita;
import isw.sigcapbackend.model.enums.EstadoDeuda;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DerivacionCitaResponseDTO {
    private Long codigoCita;
    private String dniPaciente;
    private String nombrePaciente;
    private String nombreMedico;
    private String especialidad;
    private String sede;
    private String ubicacionConsultorio;
    private EstadoDeuda estadoDeuda;
    private EstadoCita estadoCita;
    private String mensaje;
}