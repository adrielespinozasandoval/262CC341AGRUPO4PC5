package isw.sigcapbackend.service;

import isw.sigcapbackend.dto.response.EspecialidadResponseDTO;
import isw.sigcapbackend.dto.response.MedicoResponseDTO;
import isw.sigcapbackend.dto.response.PacienteResponseDTO;
import isw.sigcapbackend.dto.response.SedeResponseDTO;

import java.util.List;

/**
 * Interfaz de servicio segregada (ISP) para consulta de catalogos y pacientes de apoyo a CUS 2.1.
 */
public interface CatalogoConsultaService {

    List<SedeResponseDTO> listarSedes();

    List<EspecialidadResponseDTO> listarEspecialidades();

    List<MedicoResponseDTO> listarMedicos(Long idEspecialidad);

    PacienteResponseDTO buscarPacientePorDni(String dni);
}
