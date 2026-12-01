package isw.sigcapbackend.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;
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
public class VerificacionDisponibilidadResponseDTO {
    @Schema(description = "ID del bloque horario verificado", example = "1")
    private Long idHorario;
    @Schema(description = "Fecha consultada", example = "2026-12-07")
    private LocalDate fecha;
    @Schema(description = "Hora de inicio consultada", example = "09:30:00")
    private LocalTime horaInicio;
    @Schema(description = "Indica si el horario esta disponible para reserva", example = "true")
    private boolean disponible;
    @Schema(description = "Detalle de disponibilidad o motivo del conflicto", example = "Bloque horario disponible en Sede Lima Centro (Consultorio 3 - Piso 2).")
    private String motivo;
}
