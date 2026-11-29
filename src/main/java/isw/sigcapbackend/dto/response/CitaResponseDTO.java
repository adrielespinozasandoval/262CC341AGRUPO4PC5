package isw.sigcapbackend.dto.response;

import isw.sigcapbackend.model.enums.EstadoCita;
import isw.sigcapbackend.model.enums.TipoTarifa;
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
public class CitaResponseDTO {
    private Long codigoCita;
    private LocalDate fechaCita;
    private LocalTime horaInicio;
    private String motivoServicio;
    private TipoTarifa prioridad;
    private EstadoCita estadoActual;

    private Long idPaciente;
    private String dniPaciente;
    private String nombrePaciente;

    private Long idMedico;
    private String nombreMedico;
    private String especialidad;

    private Long idHorario;
    private Long idSede;
    private String nombreSede;
    private Integer numeroConsultorio;
    private Integer pisoConsultorio;
    private String ubicacionConsultorio;
}
