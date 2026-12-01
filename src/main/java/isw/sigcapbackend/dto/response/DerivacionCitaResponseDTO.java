package isw.sigcapbackend.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;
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
    @Schema(description = "Codigo de la cita derivada", example = "1")
    private Long codigoCita;
    @Schema(description = "DNI del paciente", example = "71234567")
    private String dniPaciente;
    @Schema(description = "Nombre completo del paciente", example = "Juan Perez")
    private String nombrePaciente;
    @Schema(description = "Nombre completo del psicologo tratante", example = "Adriel Mendoza")
    private String nombreMedico;
    @Schema(description = "Especialidad de atencion", example = "Ansiedad y Estres")
    private String especialidad;
    @Schema(description = "Nombre de la sede", example = "Sede Lima Centro")
    private String sede;
    @Schema(description = "Consultorio y piso asignado", example = "Consultorio 3 - Piso 2")
    private String ubicacionConsultorio;
    @Schema(description = "Estado verificado de la deuda (debe ser CANCELADO)", example = "CANCELADO")
    private EstadoDeuda estadoDeuda;
    @Schema(description = "Nuevo estado de la cita tras derivar", example = "EN_SALA")
    private EstadoCita estadoCita;
    @Schema(description = "Mensaje de instruccion para enfermeria", example = "Pago verificado. Derivar paciente a Consultorio 3 - Piso 2.")
    private String mensaje;
}
