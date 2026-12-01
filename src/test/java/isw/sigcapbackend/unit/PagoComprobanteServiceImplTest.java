package isw.sigcapbackend.unit;

import isw.sigcapbackend.dto.request.ProcesarPagoRequestDTO;
import isw.sigcapbackend.dto.response.ComprobanteResponseDTO;
import isw.sigcapbackend.dto.response.ResumenDeudasPendientesResponseDTO;
import isw.sigcapbackend.exception.RecursoNoEncontradoException;
import isw.sigcapbackend.exception.ReglaNegocioException;
import isw.sigcapbackend.factory.BoletaCreator;
import isw.sigcapbackend.factory.ComprobanteFactory;
import isw.sigcapbackend.factory.FacturaCreator;
import isw.sigcapbackend.mapper.ComprobanteMapper;
import isw.sigcapbackend.mapper.DeudaMapper;
import isw.sigcapbackend.model.Boleta;
import isw.sigcapbackend.model.Cita;
import isw.sigcapbackend.model.Comprobante;
import isw.sigcapbackend.model.Deuda;
import isw.sigcapbackend.model.Paciente;
import isw.sigcapbackend.model.enums.EstadoCita;
import isw.sigcapbackend.model.enums.EstadoDeuda;
import isw.sigcapbackend.model.enums.MetodoPago;
import isw.sigcapbackend.model.enums.TipoComprobante;
import isw.sigcapbackend.model.enums.TipoPersona;
import isw.sigcapbackend.repository.CitaRepository;
import isw.sigcapbackend.repository.ComprobanteRepository;
import isw.sigcapbackend.repository.DeudaRepository;
import isw.sigcapbackend.service.impl.PagoComprobanteServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PagoComprobanteServiceImplTest {

    @Mock
    private DeudaRepository deudaRepository;
    @Mock
    private CitaRepository citaRepository;
    @Mock
    private ComprobanteRepository comprobanteRepository;

    private PagoComprobanteServiceImpl service;

    @BeforeEach
    void setUp() {
        ComprobanteFactory factory = new ComprobanteFactory(List.of(new BoletaCreator(), new FacturaCreator()));
        service = new PagoComprobanteServiceImpl(
                deudaRepository,
                citaRepository,
                comprobanteRepository,
                factory,
                new ComprobanteMapper(),
                new DeudaMapper());
    }

    @Test
    void buscarDeudasPendientesPorDniFiltraCanceladasYAnuladas() {
        Deuda pendiente = crearDeudaBase(1L, EstadoDeuda.POR_CANCELAR, EstadoCita.EN_ESPERA_DE_PAGO);
        Deuda cancelada = crearDeudaBase(2L, EstadoDeuda.CANCELADO, EstadoCita.PAGADA);
        Deuda anulada = crearDeudaBase(3L, EstadoDeuda.ANULADO, EstadoCita.CANCELADA);

        when(deudaRepository.findByCitaPacienteDni("71234567"))
                .thenReturn(List.of(pendiente, cancelada, anulada));

        ResumenDeudasPendientesResponseDTO resumen = service.buscarDeudasPendientesPorDni("71234567");

        assertEquals("71234567", resumen.getDniPaciente());
        assertEquals(1, resumen.getCantidadPendientes());
        assertEquals(new BigDecimal("150.00"), resumen.getTotalPendiente());
    }

    @Test
    void procesarPagoBoletaUsaDniPacientePorDefectoYCalculaVuelto() {
        Deuda deuda = crearDeudaBase(1L, EstadoDeuda.POR_CANCELAR, EstadoCita.EN_ESPERA_DE_PAGO);
        when(deudaRepository.findByIdWithDetalle(1L)).thenReturn(Optional.of(deuda));
        when(comprobanteRepository.existsByDeudaIdDeuda(1L)).thenReturn(false);
        when(comprobanteRepository.save(any(Comprobante.class))).thenAnswer(invocation -> {
            Boleta boleta = (Boleta) invocation.getArgument(0);
            boleta.setNumComprobante(10L);
            return boleta;
        });

        ProcesarPagoRequestDTO request = ProcesarPagoRequestDTO.builder()
                .idDeuda(1L)
                .montoRecibido(new BigDecimal("200.00"))
                .metodoPago(MetodoPago.EFECTIVO)
                .tipoComprobante(TipoComprobante.BOLETA)
                .build();

        ComprobanteResponseDTO response = service.procesarPago(request);

        assertEquals(TipoComprobante.BOLETA, response.getTipo());
        assertEquals("71234567", response.getDocumentoCliente());
        assertEquals(new BigDecimal("150.00"), response.getTotalPagado());
        assertEquals(new BigDecimal("50.00"), response.getVuelto());
        assertEquals(EstadoDeuda.CANCELADO, deuda.getEstadoActual());
        assertEquals(EstadoCita.PAGADA, deuda.getCita().getEstadoActual());
        verify(deudaRepository).save(deuda);
        verify(citaRepository).save(deuda.getCita());
    }

    @Test
    void procesarPagoRechazaDeudaInexistentePagadaAnuladaMontoInsuficienteYCitaCancelada() {
        when(deudaRepository.findByIdWithDetalle(99L)).thenReturn(Optional.empty());
        ProcesarPagoRequestDTO reqInexistente = ProcesarPagoRequestDTO.builder()
                .idDeuda(99L)
                .montoRecibido(new BigDecimal("150.00"))
                .metodoPago(MetodoPago.EFECTIVO)
                .tipoComprobante(TipoComprobante.BOLETA)
                .build();
        assertThrows(RecursoNoEncontradoException.class, () -> service.procesarPago(reqInexistente));

        Deuda deudaAnulada = crearDeudaBase(2L, EstadoDeuda.ANULADO, EstadoCita.CANCELADA);
        when(deudaRepository.findByIdWithDetalle(2L)).thenReturn(Optional.of(deudaAnulada));
        ProcesarPagoRequestDTO reqAnulada = ProcesarPagoRequestDTO.builder()
                .idDeuda(2L)
                .montoRecibido(new BigDecimal("150.00"))
                .metodoPago(MetodoPago.EFECTIVO)
                .tipoComprobante(TipoComprobante.BOLETA)
                .build();
        assertThrows(ReglaNegocioException.class, () -> service.procesarPago(reqAnulada));

        Deuda deudaPendiente = crearDeudaBase(3L, EstadoDeuda.POR_CANCELAR, EstadoCita.EN_ESPERA_DE_PAGO);
        when(deudaRepository.findByIdWithDetalle(3L)).thenReturn(Optional.of(deudaPendiente));
        when(comprobanteRepository.existsByDeudaIdDeuda(3L)).thenReturn(true);
        ProcesarPagoRequestDTO reqConComprobante = ProcesarPagoRequestDTO.builder()
                .idDeuda(3L)
                .montoRecibido(new BigDecimal("150.00"))
                .metodoPago(MetodoPago.EFECTIVO)
                .tipoComprobante(TipoComprobante.BOLETA)
                .build();
        assertThrows(ReglaNegocioException.class, () -> service.procesarPago(reqConComprobante));

        when(comprobanteRepository.existsByDeudaIdDeuda(3L)).thenReturn(false);
        ProcesarPagoRequestDTO reqInsuficiente = ProcesarPagoRequestDTO.builder()
                .idDeuda(3L)
                .montoRecibido(new BigDecimal("100.00"))
                .metodoPago(MetodoPago.EFECTIVO)
                .tipoComprobante(TipoComprobante.BOLETA)
                .build();
        assertThrows(ReglaNegocioException.class, () -> service.procesarPago(reqInsuficiente));

        Deuda deudaCitaCancelada = crearDeudaBase(4L, EstadoDeuda.POR_CANCELAR, EstadoCita.CANCELADA);
        when(deudaRepository.findByIdWithDetalle(4L)).thenReturn(Optional.of(deudaCitaCancelada));
        when(comprobanteRepository.existsByDeudaIdDeuda(4L)).thenReturn(false);
        ProcesarPagoRequestDTO reqCitaCancelada = ProcesarPagoRequestDTO.builder()
                .idDeuda(4L)
                .montoRecibido(new BigDecimal("150.00"))
                .metodoPago(MetodoPago.EFECTIVO)
                .tipoComprobante(TipoComprobante.BOLETA)
                .build();
        assertThrows(ReglaNegocioException.class, () -> service.procesarPago(reqCitaCancelada));
    }

    private Deuda crearDeudaBase(Long idDeuda, EstadoDeuda estadoDeuda, EstadoCita estadoCita) {
        Paciente paciente = Paciente.builder()
                .idPersona(1L)
                .dni("71234567")
                .nombres("Juan")
                .apellidos("Perez")
                .tipo(TipoPersona.PACIENTE)
                .build();
        Cita cita = Cita.builder()
                .codigoCita(idDeuda)
                .paciente(paciente)
                .estadoActual(estadoCita)
                .build();
        return Deuda.builder()
                .idDeuda(idDeuda)
                .cita(cita)
                .concepto("Consulta Psicologica - Cita #" + idDeuda)
                .subtotal(new BigDecimal("127.12"))
                .igv(new BigDecimal("22.88"))
                .montoTotal(new BigDecimal("150.00"))
                .estadoActual(estadoDeuda)
                .build();
    }
}
