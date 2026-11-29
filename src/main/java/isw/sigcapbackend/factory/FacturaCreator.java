package isw.sigcapbackend.factory;

import isw.sigcapbackend.exception.ReglaNegocioException;
import isw.sigcapbackend.model.Comprobante;
import isw.sigcapbackend.model.Deuda;
import isw.sigcapbackend.model.Factura;
import isw.sigcapbackend.model.enums.MetodoPago;
import isw.sigcapbackend.model.enums.TipoComprobante;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDate;

@Component
public class FacturaCreator implements ComprobanteCreator {

    @Override
    public TipoComprobante getTipoComprobante() {
        return TipoComprobante.FACTURA;
    }

    @Override
    public Comprobante crear(Deuda deuda, BigDecimal totalPagado, MetodoPago metodoPago,
                             String documentoCliente, LocalDate fechaEmision) {
        if (documentoCliente == null || !documentoCliente.matches("\\d{11}")) {
            throw new ReglaNegocioException("Para emitir una Factura se requiere un RUC valido de 11 digitos.");
        }
        return Factura.builder()
                .deuda(deuda)
                .fechaEmision(fechaEmision)
                .totalPagado(totalPagado)
                .tipo(TipoComprobante.FACTURA)
                .metodoPago(metodoPago)
                .ruc(documentoCliente)
                .build();
    }
}