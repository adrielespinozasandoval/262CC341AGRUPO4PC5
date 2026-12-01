package isw.sigcapbackend.service;

import isw.sigcapbackend.dto.response.DeudaResponseDTO;
import isw.sigcapbackend.model.Cita;
import isw.sigcapbackend.model.Deuda;

import java.util.List;

/**
 * Interfaz de servicio segregada (ISP) para CUS 2.2 Generar Deuda.
 */
public interface DeudaGeneracionService {

    Deuda generarDeudaParaCita(Cita cita);

    Deuda recalcularDeudaParaCita(Cita cita);

    Deuda anularDeudaPorCita(Long codigoCita);

    DeudaResponseDTO obtenerDeudaPorId(Long idDeuda);

    DeudaResponseDTO obtenerDeudaPorCodigoCita(Long codigoCita);

    List<DeudaResponseDTO> listarDeudasPorDniPaciente(String dni);
}
