package isw.sigcapbackend.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;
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
    @Schema(description = "ID del bloque horario medico", example = "1")
    private Long idHorario;
    @Schema(description = "Dia de la semana asignado al bloque", example = "LUNES")
    private DiaSemana dia;
    @Schema(description = "Hora de inicio del bloque horario", example = "09:00:00")
    private LocalTime horaInicio;
    @Schema(description = "Hora de fin del bloque horario", example = "13:00:00")
    private LocalTime horaFin;
    @Schema(description = "Indica si el bloque horario se encuentra habilitado", example = "true")
    private Boolean disponible;

    @Schema(description = "ID del psicologo asignado", example = "1")
    private Long idMedico;
    @Schema(description = "Nombre completo del psicologo", example = "Adriel Mendoza")
    private String nombreMedico;
    @Schema(description = "ID de la especialidad del psicologo", example = "1")
    private Long idEspecialidad;
    @Schema(description = "Nombre de la especialidad", example = "Ansiedad y Estres")
    private String nombreEspecialidad;
    @Schema(description = "Tarifa base de la especialidad sin IGV", example = "127.12")
    private BigDecimal tarifaBase;

    @Schema(description = "ID de la sede", example = "1")
    private Long idSede;
    @Schema(description = "Nombre de la sede", example = "Sede Lima Centro")
    private String nombreSede;
    @Schema(description = "ID del consultorio", example = "1")
    private Long idConsultorio;
    @Schema(description = "Numero del consultorio", example = "3")
    private Integer numeroConsultorio;
    @Schema(description = "Piso del consultorio", example = "2")
    private Integer pisoConsultorio;
    @Schema(description = "Ubicacion legible del consultorio", example = "Consultorio 3 - Piso 2")
    private String ubicacionConsultorio;
    @Schema(description = "Lista de horas ya ocupadas para la fecha consultada")
    private List<LocalTime> horasOcupadas;
}
