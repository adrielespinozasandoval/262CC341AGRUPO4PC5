package isw.sigcapbackend.unit;

import isw.sigcapbackend.exception.ReglaNegocioException;
import isw.sigcapbackend.factory.BoletaCreator;
import isw.sigcapbackend.factory.ComprobanteFactory;
import isw.sigcapbackend.factory.FacturaCreator;
import isw.sigcapbackend.model.Boleta;
import isw.sigcapbackend.model.Comprobante;
import isw.sigcapbackend.model.Deuda;
import isw.sigcapbackend.model.Factura;
import isw.sigcapbackend.model.enums.EstadoDeuda;
import isw.sigcapbackend.model.enums.MetodoPago;
import isw.sigcapbackend.model.enums.TipoComprobante;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertThrows;

class ComprobanteFactoryTest {

    private ComprobanteFactory comprobanteFactory;
    private Deuda deudaEjemplo;

    @BeforeEach
    void setUp() {
        comprobanteFactory = new ComprobanteFactory(List.of(new BoletaCreator(), new FacturaCreator()));
        deudaEjemplo = Deuda.builder()
                .idDeuda(1L)
                .concepto("Consulta Psicologica")
                .subtotal(new BigDecimal("127.12"))
                .igv(new BigDecimal("22.88"))
                .montoTotal(new BigDecimal("150.00"))
                .estadoActual(EstadoDeuda.POR_CANCELAR)
                .build();
    }

    @Test
    void creaBoletaValidaConPolimorfismoYLSP() {
        Comprobante comprobante = comprobanteFactory.crearComprobante(
                TipoComprobante.BOLETA,
                deudaEjemplo,
                new BigDecimal("150.00"),
                MetodoPago.EFECTIVO,
                "71234567",
                LocalDate.of(2026, 11, 30)
        );
        comprobante.setNumComprobante(5L);

        assertInstanceOf(Boleta.class, comprobante);
        assertEquals(TipoComprobante.BOLETA, comprobante.getTipo());
        assertEquals("71234567", comprobante.getDocumentoCliente());
        assertEquals("B001-000005", comprobante.getSerieCorrelativo());
    }

    @Test
    void creaFacturaValidaConPolimorfismoYLSP() {
        Comprobante comprobante = comprobanteFactory.crearComprobante(
                TipoComprobante.FACTURA,
                deudaEjemplo,
                new BigDecimal("150.00"),
                MetodoPago.TARJETA,
                "20123456789",
                LocalDate.of(2026, 11, 30)
        );
        comprobante.setNumComprobante(12L);

        assertInstanceOf(Factura.class, comprobante);
        assertEquals(TipoComprobante.FACTURA, comprobante.getTipo());
        assertEquals("20123456789", comprobante.getDocumentoCliente());
        assertEquals("F001-000012", comprobante.getSerieCorrelativo());
    }

    @Test
    void rechazaDocumentosInvalidosSegunTipoComprobante() {
        assertThrows(ReglaNegocioException.class, () -> comprobanteFactory.crearComprobante(
                TipoComprobante.BOLETA, deudaEjemplo, new BigDecimal("150.00"),
                MetodoPago.EFECTIVO, "123", LocalDate.now()));

        assertThrows(ReglaNegocioException.class, () -> comprobanteFactory.crearComprobante(
                TipoComprobante.FACTURA, deudaEjemplo, new BigDecimal("150.00"),
                MetodoPago.YAPE_PLIN, "71234567", LocalDate.now()));
    }
}