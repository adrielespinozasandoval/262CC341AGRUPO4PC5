package isw.sigcapbackend.dto.response;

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
    private Long idHorario;
    private LocalDate fecha;
    private LocalTime horaInicio;
    private boolean disponible;
    private String motivo;
}
