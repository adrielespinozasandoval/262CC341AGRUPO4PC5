package isw.sigcapbackend.service;

import isw.sigcapbackend.dto.response.HorarioDisponibleResponseDTO;
import isw.sigcapbackend.dto.response.VerificacionDisponibilidadResponseDTO;
import isw.sigcapbackend.model.HorarioMedico;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

/**
 * Interfaz de servicio segregada (ISP) para CUS 2.3 Consultar Horarios.
 */
public interface HorarioConsultaService {

    List<HorarioDisponibleResponseDTO> consultarHorariosDisponibles(
            Long idEspecialidad, Long idMedico, Long idSede, LocalDate fecha);

    VerificacionDisponibilidadResponseDTO verificarDisponibilidad(
            Long idHorario, LocalDate fecha, LocalTime horaInicio);

    HorarioMedico validarYVerificarCruces(
            Long idHorario, Long idSedeOpcional, Long idPaciente, LocalDate fecha, LocalTime horaInicio);

    HorarioMedico validarYVerificarCruces(
            Long idHorario,
            Long idSedeOpcional,
            Long idPaciente,
            LocalDate fecha,
            LocalTime horaInicio,
            Long codigoCitaExcluida);
}
