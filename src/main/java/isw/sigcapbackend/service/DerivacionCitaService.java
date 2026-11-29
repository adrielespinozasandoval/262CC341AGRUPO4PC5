package isw.sigcapbackend.service;

import isw.sigcapbackend.dto.response.DerivacionCitaResponseDTO;

/**
 * Interfaz de servicio segregada (SOLID ISP y DIP) para CUS 5.0 Derivar Cita a Consultorio.
 */
public interface DerivacionCitaService {

    DerivacionCitaResponseDTO derivarCitaAConsultorio(Long codigoCita);
}
