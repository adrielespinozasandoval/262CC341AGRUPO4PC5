package isw.sigcapbackend.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import isw.sigcapbackend.dto.request.ProcesarPagoRequestDTO;
import isw.sigcapbackend.dto.response.ComprobanteResponseDTO;
import isw.sigcapbackend.dto.response.ResumenDeudasPendientesResponseDTO;
import isw.sigcapbackend.service.PagoComprobanteService;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/pagos")
@CrossOrigin(origins = "*")
@Tag(name = "CUS 4.0 y 4.1 - Caja, Pagos y Comprobantes",
        description = "Busqueda de deudas pendientes por DNI y emision de Boletas o Facturas")
public class PagoController {

    private final Logger logger = LoggerFactory.getLogger(this.getClass());

    private final PagoComprobanteService pagoComprobanteService;

    public PagoController(PagoComprobanteService pagoComprobanteService) {
        this.pagoComprobanteService = pagoComprobanteService;
    }

    @GetMapping("/deudas/pendientes/{dni}")
    @Operation(summary = "Buscar deudas pendientes por DNI (CUS 4.1)",
            description = "Retorna las deudas en estado POR_CANCELAR y la sumatoria total a cobrar en caja.")
    public ResponseEntity<ResumenDeudasPendientesResponseDTO> buscarDeudasPendientes(@PathVariable String dni) {
        logger.info(">buscarDeudasPendientes dni={}", dni);
        return ResponseEntity.ok(pagoComprobanteService.buscarDeudasPendientesPorDni(dni));
    }

    @PostMapping
    @Operation(summary = "Procesar pago y emitir comprobante electronico (CUS 4.0)",
            description = "Valida el monto recibido, cancela la deuda, marca la cita como PAGADA y emite BOLETA o FACTURA.")
    public ResponseEntity<ComprobanteResponseDTO> procesarPago(
            @Valid @RequestBody ProcesarPagoRequestDTO request) {
        logger.info(">procesarPago idDeuda={} tipo={} metodo={}",
                request.getIdDeuda(), request.getTipoComprobante(), request.getMetodoPago());
        ComprobanteResponseDTO comprobante = pagoComprobanteService.procesarPago(request);
        return new ResponseEntity<>(comprobante, HttpStatus.CREATED);
    }

    @GetMapping("/comprobantes")
    @Operation(summary = "Listar todos los comprobantes emitidos")
    public ResponseEntity<List<ComprobanteResponseDTO>> listarComprobantes() {
        logger.info(">listarComprobantes");
        return ResponseEntity.ok(pagoComprobanteService.listarComprobantes());
    }

    @GetMapping("/comprobantes/{numComprobante}")
    @Operation(summary = "Obtener comprobante emitido por numero")
    public ResponseEntity<ComprobanteResponseDTO> obtenerComprobante(@PathVariable Long numComprobante) {
        logger.info(">obtenerComprobante numComprobante={}", numComprobante);
        return ResponseEntity.ok(pagoComprobanteService.obtenerComprobantePorNumero(numComprobante));
    }

    @GetMapping("/comprobantes/paciente/{dni}")
    @Operation(summary = "Listar comprobantes emitidos de un paciente por DNI")
    public ResponseEntity<List<ComprobanteResponseDTO>> listarComprobantesPorDni(@PathVariable String dni) {
        logger.info(">listarComprobantesPorDni dni={}", dni);
        return ResponseEntity.ok(pagoComprobanteService.listarComprobantesPorDni(dni));
    }
}
