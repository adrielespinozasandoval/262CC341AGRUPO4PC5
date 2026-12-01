package isw.sigcapbackend.service;

import isw.sigcapbackend.dto.request.PacienteRequestDTO;
import isw.sigcapbackend.dto.response.PacienteResponseDTO;

import java.util.List;

/**
 * Interfaz de servicio segregada (ISP) para la gestion CRUD de pacientes
 * como apoyo al registro de citas medicas (CUS 2.1).
 */
public interface PacienteService {

    List<PacienteResponseDTO> listarPacientes();

    PacienteResponseDTO obtenerPacientePorId(Long idPaciente);

    PacienteResponseDTO buscarPacientePorDni(String dni);

    PacienteResponseDTO registrarPaciente(PacienteRequestDTO request);

    PacienteResponseDTO actualizarPaciente(Long idPaciente, PacienteRequestDTO request);

    void eliminarPaciente(Long idPaciente);
}
