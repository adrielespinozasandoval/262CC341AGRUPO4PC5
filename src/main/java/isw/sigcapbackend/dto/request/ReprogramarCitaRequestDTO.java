package isw.sigcapbackend.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import isw.sigcapbackend.model.enums.TipoTarifa;
import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.NotNull;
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
public class ReprogramarCitaRequestDTO {

    @Schema(description = "ID del nuevo bloque horario medico disponible", example = "1")
    @NotNull(message = "El idHorario es obligatorio.")
    private Long idHorario;

    @Schema(description = "ID de la sede de atencion (opcional para validar consistencia)", example = "1")
    private Long idSede;

    @Schema(description = "Nueva fecha de la cita medica en formato ISO (YYYY-MM-DD)", example = "2026-12-14")
    @NotNull(message = "La fecha de la cita es obligatoria.")
    @FutureOrPresent(message = "La fecha de la cita no puede ser pasada.")
    private LocalDate fechaCita;

    @Schema(description = "Nueva hora de inicio de la cita dentro del bloque horario (HH:mm:ss)", example = "10:30:00")
    @NotNull(message = "La hora de inicio es obligatoria.")
    private LocalTime horaInicio;

    @Schema(description = "Motivo actualizado de la consulta psicologica (opcional)", example = "Reprogramacion de sesion")
    @Size(max = 200, message = "El motivo del servicio no puede exceder los 200 caracteres.")
    private String motivoServicio;

    @Schema(description = "Nuevo tipo de tarifa aplicable (opcional; si se omite conserva la actual)", example = "PREFERENTE")
    private TipoTarifa prioridad;
}
