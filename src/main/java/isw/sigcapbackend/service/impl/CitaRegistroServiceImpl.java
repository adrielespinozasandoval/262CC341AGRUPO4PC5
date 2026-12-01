package isw.sigcapbackend.service.impl;

import isw.sigcapbackend.dto.response.CitaResponseDTO;
import isw.sigcapbackend.exception.RecursoNoEncontradoException;
import isw.sigcapbackend.mapper.CitaMapper;
import isw.sigcapbackend.model.Cita;
import isw.sigcapbackend.model.HorarioMedico;
import isw.sigcapbackend.model.Paciente;
import isw.sigcapbackend.model.enums.EstadoCita;
import isw.sigcapbackend.model.enums.TipoTarifa;
import isw.sigcapbackend.repository.CitaRepository;
import isw.sigcapbackend.service.CitaRegistroService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

@Service
public class CitaRegistroServiceImpl implements CitaRegistroService {

    private final CitaRepository citaRepository;
    private final CitaMapper citaMapper;

    public CitaRegistroServiceImpl(CitaRepository citaRepository, CitaMapper citaMapper) {
        this.citaRepository = citaRepository;
        this.citaMapper = citaMapper;
    }

    @Override
    @Transactional
    public Cita registrarCita(
            Paciente paciente,
            HorarioMedico horarioMedico,
            LocalDate fechaCita,
            LocalTime horaInicio,
            String motivoServicio,
            TipoTarifa prioridad) {
        TipoTarifa tarifaEfectiva = prioridad != null ? prioridad : TipoTarifa.NORMAL;
        Cita nuevaCita = Cita.builder()
                .paciente(paciente)
                .medico(horarioMedico.getMedico())
                .horarioMedico(horarioMedico)
                .fechaCita(fechaCita)
                .horaInicio(horaInicio)
                .motivoServicio(motivoServicio)
                .prioridad(tarifaEfectiva)
                .estadoActual(EstadoCita.EN_ESPERA_DE_PAGO)
                .build();
        return citaRepository.save(nuevaCita);
    }

    @Override
    @Transactional(readOnly = true)
    public List<CitaResponseDTO> listarCitas() {
        return citaRepository.findAllConDetalles().stream()
                .map(citaMapper::toDTO)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<CitaResponseDTO> listarCitasPorEstado(EstadoCita estado) {
        return citaRepository.findByEstadoActualConDetalles(estado).stream()
                .map(citaMapper::toDTO)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public CitaResponseDTO obtenerCitaPorCodigo(Long codigoCita) {
        return citaMapper.toDTO(obtenerEntidadPorCodigo(codigoCita));
    }

    @Override
    @Transactional(readOnly = true)
    public Cita obtenerEntidadPorCodigo(Long codigoCita) {
        return citaRepository.findByCodigoCitaConDetalles(codigoCita)
                .orElseThrow(() -> new RecursoNoEncontradoException(
                        "No se encontro la cita con codigo=" + codigoCita));
    }

    @Override
    @Transactional
    public Cita actualizarCita(Cita cita) {
        return citaRepository.save(cita);
    }

    @Override
    @Transactional(readOnly = true)
    public List<CitaResponseDTO> listarCitasPorDniPaciente(String dni) {
        return citaRepository.findByPacienteDniOrderByFechaCitaDescHoraInicioDesc(dni).stream()
                .map(citaMapper::toDTO)
                .toList();
    }
}
