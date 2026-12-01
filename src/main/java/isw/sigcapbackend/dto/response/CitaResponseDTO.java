package isw.sigcapbackend.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;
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
    @Schema(description = "Codigo unico de la cita medica", example = "1")
    private Long codigoCita;
    @Schema(description = "Fecha programada de la cita", example = "2026-12-07")
    private LocalDate fechaCita;
    @Schema(description = "Hora de inicio programada", example = "09:30:00")
    private LocalTime horaInicio;
    @Schema(description = "Motivo de la consulta", example = "Primera consulta psicologica")
    private String motivoServicio;
    @Schema(description = "Tipo de tarifa aplicada", example = "NORMAL")
    private TipoTarifa prioridad;
    @Schema(description = "Estado actual en el ciclo de vida de la cita", example = "EN_ESPERA_DE_PAGO")
    private EstadoCita estadoActual;

    @Schema(description = "ID del paciente", example = "3")
    private Long idPaciente;
    @Schema(description = "DNI del paciente", example = "71234567")
    private String dniPaciente;
    @Schema(description = "Nombre completo del paciente", example = "Juan Perez")
    private String nombrePaciente;

    @Schema(description = "ID del medico o psicologo asignado", example = "1")
    private Long idMedico;
    @Schema(description = "Nombre completo del medico o psicologo", example = "Adriel Mendoza")
    private String nombreMedico;
    @Schema(description = "Especialidad psicologica de la cita", example = "Ansiedad y Estres")
    private String especialidad;

    @Schema(description = "ID del bloque horario medico", example = "1")
    private Long idHorario;
    @Schema(description = "ID de la sede de atencion", example = "1")
    private Long idSede;
    @Schema(description = "Nombre de la sede", example = "Sede Lima Centro")
    private String nombreSede;
    @Schema(description = "Numero de consultorio asignado", example = "3")
    private Integer numeroConsultorio;
    @Schema(description = "Piso del consultorio", example = "2")
    private Integer pisoConsultorio;
    @Schema(description = "Etiqueta legible de ubicacion del consultorio", example = "Consultorio 3 - Piso 2")
    private String ubicacionConsultorio;
}
