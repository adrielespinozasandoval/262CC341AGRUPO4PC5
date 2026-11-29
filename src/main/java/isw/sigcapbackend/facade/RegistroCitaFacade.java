package isw.sigcapbackend.facade;

import isw.sigcapbackend.dto.request.RegistrarCitaRequestDTO;
import isw.sigcapbackend.dto.response.ResumenRegistroCitaResponseDTO;

/**
 * Patron GoF Facade (e interfaz ISP):
 * Unifica en una sola puerta de entrada transaccional la orquestacion de
 * CUS 2.3 (Consultar Horarios), CUS 2.1 (Registrar Cita) y CUS 2.2 (Generar Deuda).
 */
public interface RegistroCitaFacade {

    ResumenRegistroCitaResponseDTO registrarCitaMedica(RegistrarCitaRequestDTO request);
}
