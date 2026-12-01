package isw.sigcapbackend.service.impl;

import isw.sigcapbackend.dto.request.PacienteRequestDTO;
import isw.sigcapbackend.dto.response.PacienteResponseDTO;
import isw.sigcapbackend.exception.RecursoNoEncontradoException;
import isw.sigcapbackend.exception.ReglaNegocioException;
import isw.sigcapbackend.mapper.CatalogoMapper;
import isw.sigcapbackend.model.Paciente;
import isw.sigcapbackend.model.enums.TipoPersona;
import isw.sigcapbackend.repository.CitaRepository;
import isw.sigcapbackend.repository.PacienteRepository;
import isw.sigcapbackend.repository.PersonaRepository;
import isw.sigcapbackend.service.PacienteService;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class PacienteServiceImpl implements PacienteService {

    private final PacienteRepository pacienteRepository;
    private final PersonaRepository personaRepository;
    private final CitaRepository citaRepository;
    private final CatalogoMapper catalogoMapper;

    public PacienteServiceImpl(PacienteRepository pacienteRepository,
                               PersonaRepository personaRepository,
                               CitaRepository citaRepository,
                               CatalogoMapper catalogoMapper) {
        this.pacienteRepository = pacienteRepository;
        this.personaRepository = personaRepository;
        this.citaRepository = citaRepository;
        this.catalogoMapper = catalogoMapper;
    }

    @Override
    @Transactional(readOnly = true)
    public List<PacienteResponseDTO> listarPacientes() {
        return pacienteRepository.findAll(Sort.by(Sort.Direction.ASC, "idPersona")).stream()
                .map(catalogoMapper::toPacienteDTO)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public PacienteResponseDTO obtenerPacientePorId(Long idPaciente) {
        Paciente paciente = obtenerEntidadPorId(idPaciente);
        return catalogoMapper.toPacienteDTO(paciente);
    }

    @Override
    @Transactional(readOnly = true)
    public PacienteResponseDTO buscarPacientePorDni(String dni) {
        String dniNormalizado = dni != null ? dni.trim() : "";
        Paciente paciente = pacienteRepository.findByDni(dniNormalizado)
                .orElseThrow(() -> new RecursoNoEncontradoException(
                        "No se encontro un paciente con DNI=" + dniNormalizado));
        return catalogoMapper.toPacienteDTO(paciente);
    }

    @Override
    @Transactional
    public PacienteResponseDTO registrarPaciente(PacienteRequestDTO request) {
        String dniNormalizado = request.getDni().trim();
        if (personaRepository.existsByDni(dniNormalizado)) {
            throw new ReglaNegocioException(
                    "Ya existe una persona registrada con el DNI: " + dniNormalizado);
        }

        Paciente nuevoPaciente = Paciente.builder()
                .dni(dniNormalizado)
                .nombres(request.getNombres().trim())
                .apellidos(request.getApellidos().trim())
                .telefono(normalizarTelefono(request.getTelefono()))
                .tipo(TipoPersona.PACIENTE)
                .build();

        return catalogoMapper.toPacienteDTO(pacienteRepository.save(nuevoPaciente));
    }

    @Override
    @Transactional
    public PacienteResponseDTO actualizarPaciente(Long idPaciente, PacienteRequestDTO request) {
        Paciente paciente = obtenerEntidadPorId(idPaciente);
        String dniNormalizado = request.getDni().trim();

        if (personaRepository.existsByDniAndIdPersonaNot(dniNormalizado, idPaciente)) {
            throw new ReglaNegocioException(
                    "Ya existe otra persona registrada con el DNI: " + dniNormalizado);
        }

        paciente.setDni(dniNormalizado);
        paciente.setNombres(request.getNombres().trim());
        paciente.setApellidos(request.getApellidos().trim());
        paciente.setTelefono(normalizarTelefono(request.getTelefono()));

        return catalogoMapper.toPacienteDTO(pacienteRepository.save(paciente));
    }

    @Override
    @Transactional
    public void eliminarPaciente(Long idPaciente) {
        Paciente paciente = obtenerEntidadPorId(idPaciente);
        if (citaRepository.existsByPacienteIdPersona(idPaciente)) {
            throw new ReglaNegocioException(
                    "No se puede eliminar el paciente porque tiene citas medicas registradas.");
        }
        pacienteRepository.delete(paciente);
    }

    private Paciente obtenerEntidadPorId(Long idPaciente) {
        return pacienteRepository.findById(idPaciente)
                .orElseThrow(() -> new RecursoNoEncontradoException(
                        "No se encontro el paciente con idPaciente=" + idPaciente));
    }

    private String normalizarTelefono(String telefono) {
        if (telefono == null || telefono.isBlank()) {
            return null;
        }
        return telefono.trim();
    }
}
