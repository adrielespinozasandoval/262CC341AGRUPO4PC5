package isw.sigcapbackend.dto.request;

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

    private Long idPaciente;

    @Pattern(regexp = "^\\d{8}$", message = "El DNI del paciente debe tener exactamente 8 digitos.")
    private String dniPaciente;

    @NotNull(message = "El idHorario es obligatorio.")
    private Long idHorario;

    private Long idSede;

    @NotNull(message = "La fecha de la cita es obligatoria.")
    @FutureOrPresent(message = "La fecha de la cita no puede ser pasada.")
    private LocalDate fechaCita;

    @NotNull(message = "La hora de inicio es obligatoria.")
    private LocalTime horaInicio;

    @Size(max = 200, message = "El motivo del servicio no puede exceder los 200 caracteres.")
    private String motivoServicio;

    private TipoTarifa prioridad;
}
