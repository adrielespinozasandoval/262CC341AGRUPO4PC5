package isw.sigcapbackend.service.impl;

import isw.sigcapbackend.dto.response.HorarioDisponibleResponseDTO;
import isw.sigcapbackend.dto.response.VerificacionDisponibilidadResponseDTO;
import isw.sigcapbackend.exception.ConflictoHorarioException;
import isw.sigcapbackend.exception.RecursoNoEncontradoException;
import isw.sigcapbackend.exception.ReglaNegocioException;
import isw.sigcapbackend.mapper.HorarioMedicoMapper;
import isw.sigcapbackend.model.Cita;
import isw.sigcapbackend.model.HorarioMedico;
import isw.sigcapbackend.model.enums.DiaSemana;
import isw.sigcapbackend.model.enums.EstadoCita;
import isw.sigcapbackend.repository.CitaRepository;
import isw.sigcapbackend.repository.HorarioMedicoRepository;
import isw.sigcapbackend.service.HorarioConsultaService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;

@Service
@Transactional(readOnly = true)
public class HorarioConsultaServiceImpl implements HorarioConsultaService {

    private final HorarioMedicoRepository horarioMedicoRepository;
    private final CitaRepository citaRepository;
    private final HorarioMedicoMapper horarioMedicoMapper;

    public HorarioConsultaServiceImpl(
            HorarioMedicoRepository horarioMedicoRepository,
            CitaRepository citaRepository,
            HorarioMedicoMapper horarioMedicoMapper) {
        this.horarioMedicoRepository = horarioMedicoRepository;
        this.citaRepository = citaRepository;
        this.horarioMedicoMapper = horarioMedicoMapper;
    }

    @Override
    public List<HorarioDisponibleResponseDTO> consultarHorariosDisponibles(
            Long idEspecialidad, Long idMedico, Long idSede, LocalDate fecha) {
        DiaSemana dia = fecha != null ? DiaSemana.fromLocalDate(fecha) : null;
        List<HorarioMedico> horarios = horarioMedicoRepository
                .buscarHorariosDisponibles(idEspecialidad, idMedico, idSede, dia);

        if (fecha == null) {
            return horarios.stream()
                    .map(horarioMedicoMapper::toDTO)
                    .toList();
        }

        List<Cita> citasActivasFecha = citaRepository.findByFechaCitaAndEstadoActualNot(fecha, EstadoCita.CANCELADA);
        return horarios.stream()
                .map(horario -> {
                    Long medicoId = horario.getMedico().getIdPersona();
                    Long consultorioId = horario.getConsultorio().getIdConsultorio();
                    List<LocalTime> horasOcupadas = citasActivasFecha.stream()
                            .filter(c -> c.getMedico().getIdPersona().equals(medicoId)
                                    || c.getHorarioMedico().getConsultorio().getIdConsultorio().equals(consultorioId))
                            .map(Cita::getHoraInicio)
                            .distinct()
                            .sorted()
                            .toList();
                    return horarioMedicoMapper.toDTO(horario, horasOcupadas);
                })
                .toList();
    }

    @Override
    public VerificacionDisponibilidadResponseDTO verificarDisponibilidad(
            Long idHorario, LocalDate fecha, LocalTime horaInicio) {
        HorarioMedico horario = obtenerHorarioOError(idHorario);

        Optional<String> conflicto = detectarMotivoNoDisponible(horario, fecha, horaInicio, null, null);
        boolean disponible = conflicto.isEmpty();
        String motivo = conflicto.orElse("Bloque horario disponible en "
                + horario.getConsultorio().getSede().getNombre()
                + " (" + horario.getConsultorio().obtenerEtiquetaUbicacion() + ").");

        return VerificacionDisponibilidadResponseDTO.builder()
                .idHorario(horario.getIdHorario())
                .fecha(fecha)
                .horaInicio(horaInicio)
                .disponible(disponible)
                .motivo(motivo)
                .build();
    }

    @Override
    public HorarioMedico validarYVerificarCruces(
            Long idHorario, Long idSedeOpcional, Long idPaciente, LocalDate fecha, LocalTime horaInicio) {
        return validarYVerificarCruces(idHorario, idSedeOpcional, idPaciente, fecha, horaInicio, null);
    }

    @Override
    public HorarioMedico validarYVerificarCruces(
            Long idHorario,
            Long idSedeOpcional,
            Long idPaciente,
            LocalDate fecha,
            LocalTime horaInicio,
            Long codigoCitaExcluida) {
        HorarioMedico horario = obtenerHorarioOError(idHorario);

        if (idSedeOpcional != null
                && !horario.getConsultorio().getSede().getIdSede().equals(idSedeOpcional)) {
            throw new ReglaNegocioException(
                    "El horario seleccionado no pertenece a la sede indicada (idSede=" + idSedeOpcional + ").");
        }

        Optional<String> conflicto = detectarMotivoNoDisponible(
                horario, fecha, horaInicio, idPaciente, codigoCitaExcluida);
        if (conflicto.isPresent()) {
            throw new ConflictoHorarioException(conflicto.get());
        }
        return horario;
    }

    private HorarioMedico obtenerHorarioOError(Long idHorario) {
        return horarioMedicoRepository.findByIdConDetalles(idHorario)
                .orElseThrow(() -> new RecursoNoEncontradoException(
                        "No se encontro el bloque horario medico con id=" + idHorario));
    }

    private Optional<String> detectarMotivoNoDisponible(
            HorarioMedico horario,
            LocalDate fecha,
            LocalTime horaInicio,
            Long idPacienteOpcional,
            Long codigoCitaExcluida) {
        if (!Boolean.TRUE.equals(horario.getDisponible())) {
            return Optional.of("El bloque horario medico se encuentra inhabilitado.");
        }
        if (!horario.correspondeADia(fecha)) {
            return Optional.of("La fecha " + fecha + " (" + DiaSemana.fromLocalDate(fecha)
                    + ") no coincide con el dia del bloque horario (" + horario.getDia() + ").");
        }
        if (!horario.contieneHora(horaInicio)) {
            return Optional.of("La hora " + horaInicio + " esta fuera del rango del horario ("
                    + horario.getHoraInicio() + " - " + horario.getHoraFin() + ").");
        }

        Long idMedico = horario.getMedico().getIdPersona();
        List<Cita> citasMedico = citaRepository.findByMedicoIdPersonaAndFechaCitaAndEstadoActualNot(
                idMedico, fecha, EstadoCita.CANCELADA);
        if (citasMedico.stream().anyMatch(c -> hayCruce(c, fecha, horaInicio, codigoCitaExcluida))) {
            return Optional.of("El psicologo " + horario.getMedico().getNombreCompleto()
                    + " ya tiene una cita registrada para el " + fecha + " a las " + horaInicio + ".");
        }

        Long idConsultorio = horario.getConsultorio().getIdConsultorio();
        List<Cita> citasConsultorio = citaRepository
                .findByHorarioMedicoConsultorioIdConsultorioAndFechaCitaAndEstadoActualNot(
                        idConsultorio, fecha, EstadoCita.CANCELADA);
        if (citasConsultorio.stream().anyMatch(c -> hayCruce(c, fecha, horaInicio, codigoCitaExcluida))) {
            return Optional.of("El " + horario.getConsultorio().obtenerEtiquetaUbicacion()
                    + " ya se encuentra ocupado para el " + fecha + " a las " + horaInicio + ".");
        }

        if (idPacienteOpcional != null) {
            List<Cita> citasPaciente = citaRepository.findByPacienteIdPersonaAndFechaCitaAndEstadoActualNot(
                    idPacienteOpcional, fecha, EstadoCita.CANCELADA);
            if (citasPaciente.stream().anyMatch(c -> hayCruce(c, fecha, horaInicio, codigoCitaExcluida))) {
                return Optional.of("El paciente ya tiene otra cita registrada para el "
                        + fecha + " a las " + horaInicio + ".");
            }
        }
        return Optional.empty();
    }

    private boolean hayCruce(Cita cita, LocalDate fecha, LocalTime horaInicio, Long codigoCitaExcluida) {
        return (codigoCitaExcluida == null || !codigoCitaExcluida.equals(cita.getCodigoCita()))
                && cita.verificarCruce(fecha, horaInicio);
    }
}
