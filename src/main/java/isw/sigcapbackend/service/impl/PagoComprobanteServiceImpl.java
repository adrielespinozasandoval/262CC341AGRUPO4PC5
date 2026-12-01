package isw.sigcapbackend.service.impl;

import isw.sigcapbackend.dto.request.ProcesarPagoRequestDTO;
import isw.sigcapbackend.dto.response.ComprobanteResponseDTO;
import isw.sigcapbackend.dto.response.DeudaResponseDTO;
import isw.sigcapbackend.dto.response.ResumenDeudasPendientesResponseDTO;
import isw.sigcapbackend.exception.RecursoNoEncontradoException;
import isw.sigcapbackend.exception.ReglaNegocioException;
import isw.sigcapbackend.factory.ComprobanteFactory;
import isw.sigcapbackend.mapper.ComprobanteMapper;
import isw.sigcapbackend.mapper.DeudaMapper;
import isw.sigcapbackend.model.Cita;
import isw.sigcapbackend.model.Comprobante;
import isw.sigcapbackend.model.Deuda;
import isw.sigcapbackend.model.enums.TipoComprobante;
import isw.sigcapbackend.repository.CitaRepository;
import isw.sigcapbackend.repository.ComprobanteRepository;
import isw.sigcapbackend.repository.DeudaRepository;
import isw.sigcapbackend.service.PagoComprobanteService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.List;

@Service
public class PagoComprobanteServiceImpl implements PagoComprobanteService {

    private final DeudaRepository deudaRepository;
    private final CitaRepository citaRepository;
    private final ComprobanteRepository comprobanteRepository;
    private final ComprobanteFactory comprobanteFactory;
    private final ComprobanteMapper comprobanteMapper;
    private final DeudaMapper deudaMapper;

    public PagoComprobanteServiceImpl(DeudaRepository deudaRepository,
                                      CitaRepository citaRepository,
                                      ComprobanteRepository comprobanteRepository,
                                      ComprobanteFactory comprobanteFactory,
                                      ComprobanteMapper comprobanteMapper,
                                      DeudaMapper deudaMapper) {
        this.deudaRepository = deudaRepository;
        this.citaRepository = citaRepository;
        this.comprobanteRepository = comprobanteRepository;
        this.comprobanteFactory = comprobanteFactory;
        this.comprobanteMapper = comprobanteMapper;
        this.deudaMapper = deudaMapper;
    }

    @Override
    @Transactional(readOnly = true)
    public ResumenDeudasPendientesResponseDTO buscarDeudasPendientesPorDni(String dni) {
        List<Deuda> pendientes = deudaRepository.findByCitaPacienteDni(dni).stream()
                .filter(Deuda::estaPendiente)
                .toList();

        BigDecimal totalPendiente = pendientes.stream()
                .map(Deuda::getMontoTotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add)
                .setScale(2, RoundingMode.HALF_UP);

        List<DeudaResponseDTO> deudasDto = pendientes.stream()
                .map(deudaMapper::toDTO)
                .toList();

        return ResumenDeudasPendientesResponseDTO.builder()
                .dniPaciente(dni)
                .cantidadPendientes(deudasDto.size())
                .totalPendiente(totalPendiente)
                .deudas(deudasDto)
                .build();
    }

    @Override
    @Transactional
    public ComprobanteResponseDTO procesarPago(ProcesarPagoRequestDTO request) {
        Deuda deuda = deudaRepository.findByIdWithDetalle(request.getIdDeuda())
                .orElseThrow(() -> new RecursoNoEncontradoException(
                        "No se encontro la deuda con ID: " + request.getIdDeuda()));

        if (!deuda.estaPendiente() || comprobanteRepository.existsByDeudaIdDeuda(deuda.getIdDeuda())) {
            throw new ReglaNegocioException(
                    "La deuda #" + deuda.getIdDeuda() + " ya fue cancelada o cuenta con un comprobante emitido.");
        }

        BigDecimal montoRecibido = request.getMontoRecibido().setScale(2, RoundingMode.HALF_UP);
        if (montoRecibido.compareTo(deuda.getMontoTotal()) < 0) {
            throw new ReglaNegocioException(
                    "El monto recibido (S/ " + montoRecibido + ") es menor al total de la deuda (S/ "
                            + deuda.getMontoTotal() + ").");
        }

        Cita cita = deuda.getCita();
        if (!cita.estaActiva()) {
            throw new ReglaNegocioException("No se puede procesar el pago de una cita cancelada.");
        }
        String documento = request.getDocumentoCliente();
        if (request.getTipoComprobante() == TipoComprobante.BOLETA
                && (documento == null || documento.isBlank())) {
            documento = cita.getPaciente().getDni();
        }

        Comprobante comprobante = comprobanteFactory.crearComprobante(
                request.getTipoComprobante(),
                deuda,
                deuda.getMontoTotal(),
                request.getMetodoPago(),
                documento,
                LocalDate.now()
        );

        deuda.marcarCancelado();
        cita.marcarPagada();

        deudaRepository.save(deuda);
        citaRepository.save(cita);
        Comprobante guardado = comprobanteRepository.save(comprobante);

        BigDecimal vuelto = montoRecibido.subtract(deuda.getMontoTotal()).setScale(2, RoundingMode.HALF_UP);
        return comprobanteMapper.toDTO(guardado, montoRecibido, vuelto);
    }

    @Override
    @Transactional(readOnly = true)
    public ComprobanteResponseDTO obtenerComprobantePorNumero(Long numComprobante) {
        Comprobante comprobante = comprobanteRepository.findByIdWithDetalle(numComprobante)
                .orElseThrow(() -> new RecursoNoEncontradoException(
                        "No se encontro el comprobante numero: " + numComprobante));
        return comprobanteMapper.toDTO(comprobante);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ComprobanteResponseDTO> listarComprobantes() {
        return comprobanteRepository.findAllWithDetalle().stream()
                .map(comprobanteMapper::toDTO)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<ComprobanteResponseDTO> listarComprobantesPorDni(String dni) {
        return comprobanteRepository.findByPacienteDni(dni).stream()
                .map(comprobanteMapper::toDTO)
                .toList();
    }
}