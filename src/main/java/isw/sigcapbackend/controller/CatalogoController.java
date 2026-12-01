package isw.sigcapbackend.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import isw.sigcapbackend.dto.response.EspecialidadResponseDTO;
import isw.sigcapbackend.dto.response.MedicoResponseDTO;
import isw.sigcapbackend.dto.response.PacienteResponseDTO;
import isw.sigcapbackend.dto.response.SedeResponseDTO;
import isw.sigcapbackend.service.CatalogoConsultaService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/catalogos")
@CrossOrigin(origins = "*")
@Tag(name = "Catalogos de Apoyo - CUS 2.1", description = "Consulta de sedes, consultorios, especialidades, medicos y pacientes por DNI")
public class CatalogoController {

    private final Logger logger = LoggerFactory.getLogger(this.getClass());

    private final CatalogoConsultaService catalogoConsultaService;

    public CatalogoController(CatalogoConsultaService catalogoConsultaService) {
        this.catalogoConsultaService = catalogoConsultaService;
    }

    @GetMapping("/sedes")
    @Operation(summary = "Listar sedes y sus consultorios")
    public ResponseEntity<List<SedeResponseDTO>> listarSedes() {
        logger.info(">listarSedes");
        return ResponseEntity.ok(catalogoConsultaService.listarSedes());
    }

    @GetMapping("/especialidades")
    @Operation(summary = "Listar especialidades psicologicas y sus tarifas base")
    public ResponseEntity<List<EspecialidadResponseDTO>> listarEspecialidades() {
        logger.info(">listarEspecialidades");
        return ResponseEntity.ok(catalogoConsultaService.listarEspecialidades());
    }

    @GetMapping("/medicos")
    @Operation(summary = "Listar medicos/psicologos (filtrables por especialidad)")
    public ResponseEntity<List<MedicoResponseDTO>> listarMedicos(
            @RequestParam(required = false) Long idEspecialidad) {
        logger.info(">listarMedicos idEspecialidad={}", idEspecialidad);
        return ResponseEntity.ok(catalogoConsultaService.listarMedicos(idEspecialidad));
    }

    @GetMapping("/pacientes/dni/{dni}")
    @Operation(summary = "Buscar datos del paciente por DNI para el formulario de registro de cita")
    public ResponseEntity<PacienteResponseDTO> buscarPacientePorDni(@PathVariable String dni) {
        logger.info(">buscarPacientePorDni dni={}", dni);
        return ResponseEntity.ok(catalogoConsultaService.buscarPacientePorDni(dni));
    }
}
