package isw.sigcapbackend.mapper;

import isw.sigcapbackend.dto.response.ConsultorioResponseDTO;
import isw.sigcapbackend.dto.response.EspecialidadResponseDTO;
import isw.sigcapbackend.dto.response.MedicoResponseDTO;
import isw.sigcapbackend.dto.response.PacienteResponseDTO;
import isw.sigcapbackend.dto.response.SedeResponseDTO;
import isw.sigcapbackend.model.Consultorio;
import isw.sigcapbackend.model.Especialidad;
import isw.sigcapbackend.model.Medico;
import isw.sigcapbackend.model.Paciente;
import isw.sigcapbackend.model.Sede;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * Mapper dedicado para catalogos (SRP + patron EAA DTO).
 */
@Component
public class CatalogoMapper {

    public ConsultorioResponseDTO toConsultorioDTO(Consultorio consultorio) {
        if (consultorio == null) {
            return null;
        }
        return ConsultorioResponseDTO.builder()
                .idConsultorio(consultorio.getIdConsultorio())
                .numero(consultorio.getNumero())
                .piso(consultorio.getPiso())
                .ubicacion(consultorio.obtenerEtiquetaUbicacion())
                .build();
    }

    public SedeResponseDTO toSedeDTO(Sede sede, List<Consultorio> consultorios) {
        if (sede == null) {
            return null;
        }
        List<ConsultorioResponseDTO> consultorioDTOs = consultorios == null
                ? List.of()
                : consultorios.stream().map(this::toConsultorioDTO).toList();
        return SedeResponseDTO.builder()
                .idSede(sede.getIdSede())
                .nombre(sede.getNombre())
                .direccion(sede.getDireccion())
                .telefono(sede.getTelefono())
                .consultorios(consultorioDTOs)
                .build();
    }

    public EspecialidadResponseDTO toEspecialidadDTO(Especialidad especialidad) {
        if (especialidad == null) {
            return null;
        }
        return EspecialidadResponseDTO.builder()
                .idEspecialidad(especialidad.getIdEspecialidad())
                .nombre(especialidad.getNombre())
                .descripcion(especialidad.getDescripcion())
                .tarifaBase(especialidad.getTarifaBase())
                .build();
    }

    public MedicoResponseDTO toMedicoDTO(Medico medico) {
        if (medico == null) {
            return null;
        }
        return MedicoResponseDTO.builder()
                .idMedico(medico.getIdPersona())
                .dni(medico.getDni())
                .nombres(medico.getNombres())
                .apellidos(medico.getApellidos())
                .nombreCompleto(medico.getNombreCompleto())
                .telefono(medico.getTelefono())
                .idEspecialidad(medico.getEspecialidad().getIdEspecialidad())
                .especialidadNombre(medico.getEspecialidad().getNombre())
                .build();
    }

    public PacienteResponseDTO toPacienteDTO(Paciente paciente) {
        if (paciente == null) {
            return null;
        }
        return PacienteResponseDTO.builder()
                .idPaciente(paciente.getIdPersona())
                .dni(paciente.getDni())
                .nombres(paciente.getNombres())
                .apellidos(paciente.getApellidos())
                .nombreCompleto(paciente.getNombreCompleto())
                .telefono(paciente.getTelefono())
                .build();
    }
}
