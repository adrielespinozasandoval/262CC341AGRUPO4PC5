package isw.sigcapbackend.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import isw.sigcapbackend.dto.request.RegistrarCitaRequestDTO;
import isw.sigcapbackend.dto.response.CitaResponseDTO;
import isw.sigcapbackend.dto.response.DerivacionCitaResponseDTO;
import isw.sigcapbackend.dto.response.ResumenRegistroCitaResponseDTO;
import isw.sigcapbackend.facade.RegistroCitaFacade;
import isw.sigcapbackend.model.enums.EstadoCita;
import isw.sigcapbackend.service.CitaRegistroService;
import isw.sigcapbackend.service.DerivacionCitaService;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/citas")
@CrossOrigin(origins = "*")
@Tag(name = "CUS 2.1 - Registrar Cita Medica", description = "Registro y consulta de citas medicas (incluye CUS 2.2 y CUS 2.3)")
public class CitaController {

    private final Logger logger = LoggerFactory.getLogger(this.getClass());

    private final RegistroCitaFacade registroCitaFacade;
    private final CitaRegistroService citaRegistroService;
    private final DerivacionCitaService derivacionCitaService;

    public CitaController(RegistroCitaFacade registroCitaFacade,
                          CitaRegistroService citaRegistroService,
                          DerivacionCitaService derivacionCitaService) {
        this.registroCitaFacade = registroCitaFacade;
        this.citaRegistroService = citaRegistroService;
        this.derivacionCitaService = derivacionCitaService;
    }

    @PostMapping
    @Operation(summary = "Registrar una nueva cita medica (CUS 2.1)",
            description = "Valida disponibilidad y cruces (CUS 2.3), registra la cita en estado EN_ESPERA_DE_PAGO y genera automaticamente la deuda con IGV (CUS 2.2).")
    public ResponseEntity<ResumenRegistroCitaResponseDTO> registrarCita(
            @Valid @RequestBody RegistrarCitaRequestDTO request) {
        logger.info(">registrarCita dni={} idPaciente={} idHorario={} fecha={} hora={}",
                request.getDniPaciente(), request.getIdPaciente(), request.getIdHorario(),
                request.getFechaCita(), request.getHoraInicio());
        ResumenRegistroCitaResponseDTO resumen = registroCitaFacade.registrarCitaMedica(request);
        return new ResponseEntity<>(resumen, HttpStatus.CREATED);
    }

    @GetMapping
    @Operation(summary = "Listar todas las citas registradas")
    public ResponseEntity<List<CitaResponseDTO>> listarCitas() {
        logger.info(">listarCitas");
        return ResponseEntity.ok(citaRegistroService.listarCitas());
    }

    @GetMapping("/pendientes-derivacion")
    @Operation(
            tags = {"CUS 5.0 - Derivar Cita a Consultorio"},
            summary = "Listar citas pagadas pendientes de derivacion a consultorio (CUS 5.0)",
            description = "Lista las citas en estado PAGADA listas para que enfermeria derive al paciente a su consultorio."
    )
    public ResponseEntity<List<CitaResponseDTO>> listarCitasPendientesDerivacion() {
        logger.info(">listarCitasPendientesDerivacion");
        return ResponseEntity.ok(citaRegistroService.listarCitasPorEstado(EstadoCita.PAGADA));
    }

    @GetMapping("/{codigoCita}")
    @Operation(summary = "Obtener una cita medica por su codigo")
    public ResponseEntity<CitaResponseDTO> obtenerCitaPorCodigo(@PathVariable Long codigoCita) {
        logger.info(">obtenerCitaPorCodigo codigoCita={}", codigoCita);
        return ResponseEntity.ok(citaRegistroService.obtenerCitaPorCodigo(codigoCita));
    }

    @GetMapping("/paciente/{dni}")
    @Operation(summary = "Listar citas medicas de un paciente por DNI")
    public ResponseEntity<List<CitaResponseDTO>> listarCitasPorDni(@PathVariable String dni) {
        logger.info(">listarCitasPorDni dni={}", dni);
        return ResponseEntity.ok(citaRegistroService.listarCitasPorDniPaciente(dni));
    }

    @PatchMapping("/{codigoCita}/derivar")
    @Operation(
            tags = {"CUS 5.0 - Derivar Cita a Consultorio"},
            summary = "Derivar cita a consultorio (CUS 5.0)",
            description = "Verifica que la deuda este CANCELADO (Restriccion #8), marca la cita como EN_SALA y muestra el consultorio y piso asignado."
    )
    public ResponseEntity<DerivacionCitaResponseDTO> derivarCita(@PathVariable Long codigoCita) {
        logger.info(">derivarCita codigoCita={}", codigoCita);
        return ResponseEntity.ok(derivacionCitaService.derivarCitaAConsultorio(codigoCita));
    }
}
