package isw.sigcapbackend.facade;

import isw.sigcapbackend.dto.request.RegistrarCitaRequestDTO;
import isw.sigcapbackend.dto.request.ReprogramarCitaRequestDTO;
import isw.sigcapbackend.dto.response.CitaResponseDTO;
import isw.sigcapbackend.dto.response.DeudaResponseDTO;
import isw.sigcapbackend.dto.response.ResumenRegistroCitaResponseDTO;
import isw.sigcapbackend.exception.RecursoNoEncontradoException;
import isw.sigcapbackend.exception.ReglaNegocioException;
import isw.sigcapbackend.mapper.CitaMapper;
import isw.sigcapbackend.mapper.DeudaMapper;
import isw.sigcapbackend.model.Cita;
import isw.sigcapbackend.model.Deuda;
import isw.sigcapbackend.model.HorarioMedico;
import isw.sigcapbackend.model.Paciente;
import isw.sigcapbackend.observer.CitaSujetoObservable;
import isw.sigcapbackend.repository.PacienteRepository;
import isw.sigcapbackend.service.CitaRegistroService;
import isw.sigcapbackend.service.DeudaGeneracionService;
import isw.sigcapbackend.service.HorarioConsultaService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class RegistroCitaFacadeImpl implements RegistroCitaFacade {

    private final PacienteRepository pacienteRepository;
    private final HorarioConsultaService horarioConsultaService;
    private final CitaRegistroService citaRegistroService;
    private final DeudaGeneracionService deudaGeneracionService;
    private final CitaSujetoObservable citaSujetoObservable;
    private final CitaMapper citaMapper;
    private final DeudaMapper deudaMapper;

    public RegistroCitaFacadeImpl(
            PacienteRepository pacienteRepository,
            HorarioConsultaService horarioConsultaService,
            CitaRegistroService citaRegistroService,
            DeudaGeneracionService deudaGeneracionService,
            CitaSujetoObservable citaSujetoObservable,
            CitaMapper citaMapper,
            DeudaMapper deudaMapper) {
        this.pacienteRepository = pacienteRepository;
        this.horarioConsultaService = horarioConsultaService;
        this.citaRegistroService = citaRegistroService;
        this.deudaGeneracionService = deudaGeneracionService;
        this.citaSujetoObservable = citaSujetoObservable;
        this.citaMapper = citaMapper;
        this.deudaMapper = deudaMapper;
    }

    @Override
    @Transactional
    public ResumenRegistroCitaResponseDTO registrarCitaMedica(RegistrarCitaRequestDTO request) {
        Paciente paciente = resolverPaciente(request);

        // 1. CUS 2.3 (<<include>>): validar sede, bloque horario y cruces de medico/consultorio/paciente
        HorarioMedico horarioValidado = horarioConsultaService.validarYVerificarCruces(
                request.getIdHorario(),
                request.getIdSede(),
                paciente.getIdPersona(),
                request.getFechaCita(),
                request.getHoraInicio());

        // 2. CUS 2.1: registrar la cita medica en estado EN_ESPERA_DE_PAGO
        Cita citaRegistrada = citaRegistroService.registrarCita(
                paciente,
                horarioValidado,
                request.getFechaCita(),
                request.getHoraInicio(),
                request.getMotivoServicio(),
                request.getPrioridad());

        // 3. CUS 2.2 (<<include>>): calcular tarifa + IGV (18%) y generar deuda en estado POR_CANCELAR
        Deuda deudaGenerada = deudaGeneracionService.generarDeudaParaCita(citaRegistrada);

        // 4. Patron GoF Observer: notificar a los observadores registrados
        citaSujetoObservable.notificarObservadores(citaRegistrada, deudaGenerada);

        CitaResponseDTO citaDTO = citaMapper.toDTO(citaRegistrada);
        DeudaResponseDTO deudaDTO = deudaMapper.toDTO(deudaGenerada);
        String mensajeConfirmacion = String.format(
                "Cita #%d registrada con exito para %s en %s (%s). Deuda #%d generada por S/ %.2f (IGV incluido) en estado %s.",
                citaDTO.getCodigoCita(),
                citaDTO.getNombrePaciente(),
                citaDTO.getNombreSede(),
                citaDTO.getUbicacionConsultorio(),
                deudaDTO.getIdDeuda(),
                deudaDTO.getMontoTotal(),
                deudaDTO.getEstadoActual());

        return ResumenRegistroCitaResponseDTO.builder()
                .cita(citaDTO)
                .deuda(deudaDTO)
                .mensajeConfirmacion(mensajeConfirmacion)
                .build();
    }

    @Override
    @Transactional
    public ResumenRegistroCitaResponseDTO reprogramarCitaMedica(Long codigoCita, ReprogramarCitaRequestDTO request) {
        Cita cita = citaRegistroService.obtenerEntidadPorCodigo(codigoCita);
        if (!cita.puedeModificarseOCancelarse()) {
            throw new ReglaNegocioException(
                    "Solo se pueden reprogramar citas en estado EN_ESPERA_DE_PAGO. Estado actual: "
                            + cita.getEstadoActual());
        }

        // 1. CUS 2.3: validar nuevo horario y cruces excluyendo la cita actual
        HorarioMedico nuevoHorario = horarioConsultaService.validarYVerificarCruces(
                request.getIdHorario(),
                request.getIdSede(),
                cita.getPaciente().getIdPersona(),
                request.getFechaCita(),
                request.getHoraInicio(),
                codigoCita);

        // 2. CUS 2.1: actualizar datos de la cita
        cita.setHorarioMedico(nuevoHorario);
        cita.setMedico(nuevoHorario.getMedico());
        cita.setFechaCita(request.getFechaCita());
        cita.setHoraInicio(request.getHoraInicio());
        if (request.getMotivoServicio() != null) {
            cita.setMotivoServicio(request.getMotivoServicio());
        }
        if (request.getPrioridad() != null) {
            cita.setPrioridad(request.getPrioridad());
        }
        Cita citaActualizada = citaRegistroService.actualizarCita(cita);

        // 3. CUS 2.2: recalcular la deuda pendiente segun nueva especialidad/prioridad
        Deuda deudaActualizada = deudaGeneracionService.recalcularDeudaParaCita(citaActualizada);

        CitaResponseDTO citaDTO = citaMapper.toDTO(citaActualizada);
        DeudaResponseDTO deudaDTO = deudaMapper.toDTO(deudaActualizada);
        String mensajeConfirmacion = String.format(
                "Cita #%d reprogramada para el %s a las %s en %s (%s). Deuda #%d actualizada a S/ %.2f (%s).",
                citaDTO.getCodigoCita(),
                citaDTO.getFechaCita(),
                citaDTO.getHoraInicio(),
                citaDTO.getNombreSede(),
                citaDTO.getUbicacionConsultorio(),
                deudaDTO.getIdDeuda(),
                deudaDTO.getMontoTotal(),
                deudaDTO.getEstadoActual());

        return ResumenRegistroCitaResponseDTO.builder()
                .cita(citaDTO)
                .deuda(deudaDTO)
                .mensajeConfirmacion(mensajeConfirmacion)
                .build();
    }

    @Override
    @Transactional
    public ResumenRegistroCitaResponseDTO cancelarCitaMedica(Long codigoCita) {
        Cita cita = citaRegistroService.obtenerEntidadPorCodigo(codigoCita);
        if (!cita.puedeModificarseOCancelarse()) {
            throw new ReglaNegocioException(
                    "Solo se pueden cancelar citas en estado EN_ESPERA_DE_PAGO. Estado actual: "
                            + cita.getEstadoActual());
        }

        cita.marcarCancelada();
        Cita citaCancelada = citaRegistroService.actualizarCita(cita);
        Deuda deudaAnulada = deudaGeneracionService.anularDeudaPorCita(codigoCita);

        CitaResponseDTO citaDTO = citaMapper.toDTO(citaCancelada);
        DeudaResponseDTO deudaDTO = deudaMapper.toDTO(deudaAnulada);
        String mensajeConfirmacion = String.format(
                "Cita #%d cancelada correctamente y bloque horario (%s %s) liberado. Deuda #%d marcada como %s.",
                citaDTO.getCodigoCita(),
                citaDTO.getFechaCita(),
                citaDTO.getHoraInicio(),
                deudaDTO.getIdDeuda(),
                deudaDTO.getEstadoActual());

        return ResumenRegistroCitaResponseDTO.builder()
                .cita(citaDTO)
                .deuda(deudaDTO)
                .mensajeConfirmacion(mensajeConfirmacion)
                .build();
    }

    private Paciente resolverPaciente(RegistrarCitaRequestDTO request) {
        if (request.getIdPaciente() != null) {
            return pacienteRepository.findById(request.getIdPaciente())
                    .orElseThrow(() -> new RecursoNoEncontradoException(
                            "No se encontro el paciente con idPaciente=" + request.getIdPaciente()));
        }
        if (request.getDniPaciente() != null && !request.getDniPaciente().isBlank()) {
            return pacienteRepository.findByDni(request.getDniPaciente().trim())
                    .orElseThrow(() -> new RecursoNoEncontradoException(
                            "No se encontro el paciente con DNI=" + request.getDniPaciente()));
        }
        throw new ReglaNegocioException("Debe proporcionar idPaciente o dniPaciente para registrar la cita.");
    }
}
