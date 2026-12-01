package isw.sigcapbackend.service.impl;

import isw.sigcapbackend.dto.response.DeudaResponseDTO;
import isw.sigcapbackend.exception.RecursoNoEncontradoException;
import isw.sigcapbackend.exception.ReglaNegocioException;
import isw.sigcapbackend.mapper.DeudaMapper;
import isw.sigcapbackend.model.Cita;
import isw.sigcapbackend.model.Deuda;
import isw.sigcapbackend.model.Especialidad;
import isw.sigcapbackend.model.enums.TipoTarifa;
import isw.sigcapbackend.repository.DeudaRepository;
import isw.sigcapbackend.service.DeudaGeneracionService;
import isw.sigcapbackend.service.strategy.CalculadorMontoDeudaStrategy;
import isw.sigcapbackend.service.strategy.ResultadoCalculoDeuda;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;

@Service
public class DeudaGeneracionServiceImpl implements DeudaGeneracionService {

    private final DeudaRepository deudaRepository;
    private final DeudaMapper deudaMapper;
    private final Map<TipoTarifa, CalculadorMontoDeudaStrategy> estrategiasPorTipo;

    public DeudaGeneracionServiceImpl(
            DeudaRepository deudaRepository,
            DeudaMapper deudaMapper,
            List<CalculadorMontoDeudaStrategy> estrategias) {
        this.deudaRepository = deudaRepository;
        this.deudaMapper = deudaMapper;
        this.estrategiasPorTipo = new EnumMap<>(TipoTarifa.class);
        for (CalculadorMontoDeudaStrategy estrategia : estrategias) {
            this.estrategiasPorTipo.put(estrategia.getTipoTarifa(), estrategia);
        }
    }

    @Override
    @Transactional
    public Deuda generarDeudaParaCita(Cita cita) {
        ResultadoCalculoDeuda calculo = calcularParaCita(cita);
        String concepto = construirConcepto(cita, calculo);

        Deuda nuevaDeuda = cita.crearDeuda(
                concepto,
                calculo.subtotal(),
                calculo.igv(),
                calculo.montoTotal());
        return deudaRepository.save(nuevaDeuda);
    }

    @Override
    @Transactional
    public Deuda recalcularDeudaParaCita(Cita cita) {
        Deuda deuda = obtenerDeudaEntidadPorCita(cita.getCodigoCita());
        if (!deuda.estaPendiente()) {
            throw new ReglaNegocioException(
                    "Solo se puede recalcular una deuda pendiente. Estado actual: " + deuda.getEstadoActual());
        }

        ResultadoCalculoDeuda calculo = calcularParaCita(cita);
        String concepto = construirConcepto(cita, calculo);
        deuda.actualizarCalculo(concepto, calculo.subtotal(), calculo.igv(), calculo.montoTotal());
        return deudaRepository.save(deuda);
    }

    @Override
    @Transactional
    public Deuda anularDeudaPorCita(Long codigoCita) {
        Deuda deuda = obtenerDeudaEntidadPorCita(codigoCita);
        if (!deuda.estaPendiente()) {
            throw new ReglaNegocioException(
                    "Solo se puede anular una deuda pendiente. Estado actual: " + deuda.getEstadoActual());
        }
        deuda.marcarAnulada();
        return deudaRepository.save(deuda);
    }

    private Deuda obtenerDeudaEntidadPorCita(Long codigoCita) {
        return deudaRepository.findByCitaCodigoCita(codigoCita)
                .orElseThrow(() -> new RecursoNoEncontradoException(
                        "No se encontro una deuda asociada a la cita con codigo=" + codigoCita));
    }

    private ResultadoCalculoDeuda calcularParaCita(Cita cita) {
        Especialidad especialidad = cita.getMedico().getEspecialidad();
        TipoTarifa tipoTarifa = cita.getPrioridad() != null ? cita.getPrioridad() : TipoTarifa.NORMAL;

        CalculadorMontoDeudaStrategy estrategia = estrategiasPorTipo.get(tipoTarifa);
        if (estrategia == null) {
            throw new ReglaNegocioException("No existe estrategia de calculo para la tarifa: " + tipoTarifa);
        }
        return estrategia.calcular(especialidad.getTarifaBase());
    }

    private String construirConcepto(Cita cita, ResultadoCalculoDeuda calculo) {
        Especialidad especialidad = cita.getMedico().getEspecialidad();
        return String.format("Consulta Psicologica - %s (%s) - Cita #%d",
                especialidad.getNombre(), calculo.detalleCalculo(), cita.getCodigoCita());
    }

    @Override
    @Transactional(readOnly = true)
    public DeudaResponseDTO obtenerDeudaPorId(Long idDeuda) {
        Deuda deuda = deudaRepository.findByIdWithDetalle(idDeuda)
                .orElseThrow(() -> new RecursoNoEncontradoException(
                        "No se encontro la deuda con ID=" + idDeuda));
        return deudaMapper.toDTO(deuda);
    }

    @Override
    @Transactional(readOnly = true)
    public DeudaResponseDTO obtenerDeudaPorCodigoCita(Long codigoCita) {
        Deuda deuda = deudaRepository.findByCitaCodigoCita(codigoCita)
                .orElseThrow(() -> new RecursoNoEncontradoException(
                        "No se encontro una deuda asociada a la cita con codigo=" + codigoCita));
        return deudaMapper.toDTO(deuda);
    }

    @Override
    @Transactional(readOnly = true)
    public List<DeudaResponseDTO> listarDeudasPorDniPaciente(String dni) {
        return deudaRepository.findByCitaPacienteDni(dni).stream()
                .map(deudaMapper::toDTO)
                .toList();
    }
}
