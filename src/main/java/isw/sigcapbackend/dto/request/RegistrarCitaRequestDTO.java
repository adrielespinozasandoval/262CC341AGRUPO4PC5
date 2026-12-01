package isw.sigcapbackend.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import isw.sigcapbackend.model.enums.TipoTarifa;
import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RegistrarCitaRequestDTO {

    @Schema(description = "ID interno del paciente (opcional si se envia dniPaciente)", example = "3")
    private Long idPaciente;

    @Schema(description = "DNI de 8 digitos del paciente (opcional si se envia idPaciente)", example = "71234567")
    @Pattern(regexp = "^\\d{8}$", message = "El DNI del paciente debe tener exactamente 8 digitos.")
    private String dniPaciente;

    @Schema(description = "ID del bloque horario medico disponible", example = "1")
    @NotNull(message = "El idHorario es obligatorio.")
    private Long idHorario;

    @Schema(description = "ID de la sede de atencion (opcional para validar consistencia)", example = "1")
    private Long idSede;

    @Schema(description = "Fecha de la cita medica en formato ISO (YYYY-MM-DD)", example = "2026-12-07")
    @NotNull(message = "La fecha de la cita es obligatoria.")
    @FutureOrPresent(message = "La fecha de la cita no puede ser pasada.")
    private LocalDate fechaCita;

    @Schema(description = "Hora de inicio de la cita dentro del bloque horario (HH:mm:ss)", example = "09:30:00")
    @NotNull(message = "La hora de inicio es obligatoria.")
    private LocalTime horaInicio;

    @Schema(description = "Motivo de la consulta psicologica", example = "Primera consulta psicologica")
    @Size(max = 200, message = "El motivo del servicio no puede exceder los 200 caracteres.")
    private String motivoServicio;

    @Schema(description = "Tipo de tarifa aplicable (NORMAL, PREFERENTE o CONVENIO). Por defecto NORMAL", example = "NORMAL")
    private TipoTarifa prioridad;
}
