package isw.sigcapbackend.service;

import isw.sigcapbackend.dto.response.CitaResponseDTO;
import isw.sigcapbackend.model.Cita;
import isw.sigcapbackend.model.HorarioMedico;
import isw.sigcapbackend.model.Paciente;
import isw.sigcapbackend.model.enums.EstadoCita;
import isw.sigcapbackend.model.enums.TipoTarifa;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

/**
 * Interfaz de servicio segregada (ISP) para CUS 2.1 Registrar Cita Medica.
 */
public interface CitaRegistroService {

    Cita registrarCita(
            Paciente paciente,
            HorarioMedico horarioMedico,
            LocalDate fechaCita,
            LocalTime horaInicio,
            String motivoServicio,
            TipoTarifa prioridad);

    List<CitaResponseDTO> listarCitas();

    List<CitaResponseDTO> listarCitasPorEstado(EstadoCita estado);

    CitaResponseDTO obtenerCitaPorCodigo(Long codigoCita);

    Cita obtenerEntidadPorCodigo(Long codigoCita);

    Cita actualizarCita(Cita cita);

    List<CitaResponseDTO> listarCitasPorDniPaciente(String dni);
}
