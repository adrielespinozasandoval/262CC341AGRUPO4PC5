package isw.sigcapbackend.service.impl;

import isw.sigcapbackend.dto.response.DerivacionCitaResponseDTO;
import isw.sigcapbackend.exception.RecursoNoEncontradoException;
import isw.sigcapbackend.exception.ReglaNegocioException;
import isw.sigcapbackend.model.Cita;
import isw.sigcapbackend.model.Deuda;
import isw.sigcapbackend.model.enums.EstadoCita;
import isw.sigcapbackend.repository.CitaRepository;
import isw.sigcapbackend.repository.DeudaRepository;
import isw.sigcapbackend.service.DerivacionCitaService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class DerivacionCitaServiceImpl implements DerivacionCitaService {

    private final CitaRepository citaRepository;
    private final DeudaRepository deudaRepository;

    public DerivacionCitaServiceImpl(CitaRepository citaRepository, DeudaRepository deudaRepository) {
        this.citaRepository = citaRepository;
        this.deudaRepository = deudaRepository;
    }

    @Override
    @Transactional
    public DerivacionCitaResponseDTO derivarCitaAConsultorio(Long codigoCita) {
        Cita cita = citaRepository.findByCodigoCitaConDetalles(codigoCita)
                .orElseThrow(() -> new RecursoNoEncontradoException(
                        "No se encontro la cita con codigo: " + codigoCita));

        if (!cita.estaActiva()) {
            throw new ReglaNegocioException("No se puede derivar una cita cancelada.");
        }
        if (cita.getEstadoActual() == EstadoCita.EN_SALA) {
            throw new ReglaNegocioException("La cita #" + codigoCita + " ya fue derivada a consultorio.");
        }
        if (cita.getEstadoActual() == EstadoCita.ATENDIDA) {
            throw new ReglaNegocioException("La cita #" + codigoCita + " ya fue atendida.");
        }

        Deuda deuda = deudaRepository.findByCitaCodigoCita(codigoCita)
                .orElseThrow(() -> new RecursoNoEncontradoException(
                        "No existe deuda asociada a la cita #" + codigoCita));

        // Restriccion #8 de la Arquitectura 4+1: toda cita debe estar pagada antes de derivar
        if (!deuda.estaCancelada()) {
            throw new ReglaNegocioException(
                    "No se puede derivar la cita #" + codigoCita
                            + ": la deuda se encuentra en estado " + deuda.getEstadoActual() + ".");
        }

        cita.marcarEnSala();
        citaRepository.save(cita);

        String ubicacion = cita.obtenerUbicacionConsultorio();
        return DerivacionCitaResponseDTO.builder()
                .codigoCita(cita.getCodigoCita())
                .dniPaciente(cita.getPaciente().getDni())
                .nombrePaciente(cita.getPaciente().getNombreCompleto())
                .nombreMedico(cita.getMedico().getNombreCompleto())
                .especialidad(cita.getMedico().getEspecialidad().getNombre())
                .sede(cita.getHorarioMedico().getConsultorio().getSede().getNombre())
                .ubicacionConsultorio(ubicacion)
                .estadoDeuda(deuda.getEstadoActual())
                .estadoCita(cita.getEstadoActual())
                .mensaje("Pago verificado. Derivar paciente a " + ubicacion + ".")
                .build();
    }
}