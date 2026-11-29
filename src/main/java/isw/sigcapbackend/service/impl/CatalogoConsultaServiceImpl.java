package isw.sigcapbackend.service.impl;

import isw.sigcapbackend.dto.response.EspecialidadResponseDTO;
import isw.sigcapbackend.dto.response.MedicoResponseDTO;
import isw.sigcapbackend.dto.response.PacienteResponseDTO;
import isw.sigcapbackend.dto.response.SedeResponseDTO;
import isw.sigcapbackend.exception.RecursoNoEncontradoException;
import isw.sigcapbackend.mapper.CatalogoMapper;
import isw.sigcapbackend.model.Consultorio;
import isw.sigcapbackend.model.Medico;
import isw.sigcapbackend.model.Paciente;
import isw.sigcapbackend.repository.ConsultorioRepository;
import isw.sigcapbackend.repository.EspecialidadRepository;
import isw.sigcapbackend.repository.MedicoRepository;
import isw.sigcapbackend.repository.PacienteRepository;
import isw.sigcapbackend.repository.SedeRepository;
import isw.sigcapbackend.service.CatalogoConsultaService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional(readOnly = true)
public class CatalogoConsultaServiceImpl implements CatalogoConsultaService {

    private final SedeRepository sedeRepository;
    private final ConsultorioRepository consultorioRepository;
    private final EspecialidadRepository especialidadRepository;
    private final MedicoRepository medicoRepository;
    private final PacienteRepository pacienteRepository;
    private final CatalogoMapper catalogoMapper;

    public CatalogoConsultaServiceImpl(
            SedeRepository sedeRepository,
            ConsultorioRepository consultorioRepository,
            EspecialidadRepository especialidadRepository,
            MedicoRepository medicoRepository,
            PacienteRepository pacienteRepository,
            CatalogoMapper catalogoMapper) {
        this.sedeRepository = sedeRepository;
        this.consultorioRepository = consultorioRepository;
        this.especialidadRepository = especialidadRepository;
        this.medicoRepository = medicoRepository;
        this.pacienteRepository = pacienteRepository;
        this.catalogoMapper = catalogoMapper;
    }

    @Override
    public List<SedeResponseDTO> listarSedes() {
        return sedeRepository.findAll().stream()
                .map(sede -> {
                    List<Consultorio> consultorios = consultorioRepository.findBySedeIdSede(sede.getIdSede());
                    return catalogoMapper.toSedeDTO(sede, consultorios);
                })
                .toList();
    }

    @Override
    public List<EspecialidadResponseDTO> listarEspecialidades() {
        return especialidadRepository.findAll().stream()
                .map(catalogoMapper::toEspecialidadDTO)
                .toList();
    }

    @Override
    public List<MedicoResponseDTO> listarMedicos(Long idEspecialidad) {
        List<Medico> medicos = idEspecialidad == null
                ? medicoRepository.findAllConEspecialidad()
                : medicoRepository.findByEspecialidadIdEspecialidad(idEspecialidad);
        return medicos.stream()
                .map(catalogoMapper::toMedicoDTO)
                .toList();
    }

    @Override
    public PacienteResponseDTO buscarPacientePorDni(String dni) {
        Paciente paciente = pacienteRepository.findByDni(dni)
                .orElseThrow(() -> new RecursoNoEncontradoException(
                        "No se encontro un paciente registrado con DNI=" + dni));
        return catalogoMapper.toPacienteDTO(paciente);
    }
}
