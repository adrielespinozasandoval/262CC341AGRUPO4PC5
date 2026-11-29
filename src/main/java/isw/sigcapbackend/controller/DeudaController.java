package isw.sigcapbackend.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import isw.sigcapbackend.dto.response.DeudaResponseDTO;
import isw.sigcapbackend.service.DeudaGeneracionService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/deudas")
@CrossOrigin(origins = "*")
@Tag(name = "CUS 2.2 - Consultar Deudas Generadas", description = "Consulta de deudas generadas al registrar citas medicas")
public class DeudaController {

    private final DeudaGeneracionService deudaGeneracionService;

    public DeudaController(DeudaGeneracionService deudaGeneracionService) {
        this.deudaGeneracionService = deudaGeneracionService;
    }

    @GetMapping("/cita/{codigoCita}")
    @Operation(summary = "Obtener la deuda generada para una cita medica")
    public ResponseEntity<DeudaResponseDTO> obtenerPorCodigoCita(@PathVariable Long codigoCita) {
        return ResponseEntity.ok(deudaGeneracionService.obtenerDeudaPorCodigoCita(codigoCita));
    }

    @GetMapping("/paciente/{dni}")
    @Operation(summary = "Listar deudas de un paciente por DNI")
    public ResponseEntity<List<DeudaResponseDTO>> listarPorDniPaciente(@PathVariable String dni) {
        return ResponseEntity.ok(deudaGeneracionService.listarDeudasPorDniPaciente(dni));
    }
}
