package isw.sigcapbackend.facade;

import isw.sigcapbackend.dto.request.RegistrarCitaRequestDTO;
import isw.sigcapbackend.dto.request.ReprogramarCitaRequestDTO;
import isw.sigcapbackend.dto.response.ResumenRegistroCitaResponseDTO;

/**
 * Patron GoF Facade (e interfaz ISP):
 * Unifica en una sola puerta de entrada transaccional la orquestacion de
 * CUS 2.3 (Consultar Horarios), CUS 2.1 (Registrar, Reprogramar y Cancelar Cita)
 * y CUS 2.2 (Generar, Recalcular y Anular Deuda).
 */
public interface RegistroCitaFacade {

    ResumenRegistroCitaResponseDTO registrarCitaMedica(RegistrarCitaRequestDTO request);

    ResumenRegistroCitaResponseDTO reprogramarCitaMedica(Long codigoCita, ReprogramarCitaRequestDTO request);

    ResumenRegistroCitaResponseDTO cancelarCitaMedica(Long codigoCita);
}
