package isw.sigcapbackend.service;

import isw.sigcapbackend.dto.request.ProcesarPagoRequestDTO;
import isw.sigcapbackend.dto.response.ComprobanteResponseDTO;
import isw.sigcapbackend.dto.response.ResumenDeudasPendientesResponseDTO;

import java.util.List;

/**
 * Interfaz de servicio segregada (SOLID ISP y DIP) para CUS 4.0 Procesar Pago y Comprobante
 * (incluye CUS 4.1 Buscar Deuda).
 */
public interface PagoComprobanteService {

    ResumenDeudasPendientesResponseDTO buscarDeudasPendientesPorDni(String dni);

    ComprobanteResponseDTO procesarPago(ProcesarPagoRequestDTO request);

    ComprobanteResponseDTO obtenerComprobantePorNumero(Long numComprobante);

    List<ComprobanteResponseDTO> listarComprobantes();

    List<ComprobanteResponseDTO> listarComprobantesPorDni(String dni);
}
