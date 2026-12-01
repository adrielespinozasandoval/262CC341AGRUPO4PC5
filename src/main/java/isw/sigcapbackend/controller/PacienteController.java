package isw.sigcapbackend.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import isw.sigcapbackend.dto.request.PacienteRequestDTO;
import isw.sigcapbackend.dto.response.PacienteResponseDTO;
import isw.sigcapbackend.service.PacienteService;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/pacientes")
@CrossOrigin(origins = "*")
@Tag(name = "Pacientes - Apoyo CUS 2.1",
        description = "CRUD completo de pacientes (GET, POST, PUT, DELETE) para el registro y gestion de citas")
public class PacienteController {

    private final Logger logger = LoggerFactory.getLogger(this.getClass());

    private final PacienteService pacienteService;

    public PacienteController(PacienteService pacienteService) {
        this.pacienteService = pacienteService;
    }

    @GetMapping
    @Operation(summary = "Listar todos los pacientes registrados")
    public ResponseEntity<List<PacienteResponseDTO>> listarPacientes() {
        logger.info(">listarPacientes");
        return ResponseEntity.ok(pacienteService.listarPacientes());
    }

    @GetMapping("/{idPaciente}")
    @Operation(summary = "Obtener un paciente por su ID")
    public ResponseEntity<PacienteResponseDTO> obtenerPacientePorId(@PathVariable Long idPaciente) {
        logger.info(">obtenerPacientePorId idPaciente={}", idPaciente);
        return ResponseEntity.ok(pacienteService.obtenerPacientePorId(idPaciente));
    }

    @GetMapping("/dni/{dni}")
    @Operation(summary = "Buscar un paciente por su DNI")
    public ResponseEntity<PacienteResponseDTO> buscarPacientePorDni(@PathVariable String dni) {
        logger.info(">buscarPacientePorDni dni={}", dni);
        return ResponseEntity.ok(pacienteService.buscarPacientePorDni(dni));
    }

    @PostMapping
    @Operation(summary = "Registrar un nuevo paciente")
    public ResponseEntity<PacienteResponseDTO> registrarPaciente(
            @Valid @RequestBody PacienteRequestDTO request) {
        logger.info(">registrarPaciente dni={}", request.getDni());
        return new ResponseEntity<>(pacienteService.registrarPaciente(request), HttpStatus.CREATED);
    }

    @PutMapping("/{idPaciente}")
    @Operation(summary = "Actualizar los datos de un paciente existente")
    public ResponseEntity<PacienteResponseDTO> actualizarPaciente(
            @PathVariable Long idPaciente,
            @Valid @RequestBody PacienteRequestDTO request) {
        logger.info(">actualizarPaciente idPaciente={} dni={}", idPaciente, request.getDni());
        return ResponseEntity.ok(pacienteService.actualizarPaciente(idPaciente, request));
    }

    @DeleteMapping("/{idPaciente}")
    @Operation(summary = "Eliminar un paciente sin citas medicas asociadas")
    public ResponseEntity<Void> eliminarPaciente(@PathVariable Long idPaciente) {
        logger.info(">eliminarPaciente idPaciente={}", idPaciente);
        pacienteService.eliminarPaciente(idPaciente);
        return ResponseEntity.noContent().build();
    }
}
