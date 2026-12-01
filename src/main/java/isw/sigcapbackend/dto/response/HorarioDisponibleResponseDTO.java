package isw.sigcapbackend.dto.response;

import isw.sigcapbackend.model.enums.DiaSemana;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalTime;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class HorarioDisponibleResponseDTO {
    private Long idHorario;
    private DiaSemana dia;
    private LocalTime horaInicio;
    private LocalTime horaFin;
    private Boolean disponible;

    private Long idMedico;
    private String nombreMedico;
    private Long idEspecialidad;
    private String nombreEspecialidad;
    private BigDecimal tarifaBase;

    private Long idSede;
    private String nombreSede;
    private Long idConsultorio;
    private Integer numeroConsultorio;
    private Integer pisoConsultorio;
    private String ubicacionConsultorio;
    private List<LocalTime> horasOcupadas;
}
