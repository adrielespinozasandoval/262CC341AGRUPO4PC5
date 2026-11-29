package isw.sigcapbackend.factory;

import isw.sigcapbackend.exception.ReglaNegocioException;
import isw.sigcapbackend.model.Boleta;
import isw.sigcapbackend.model.Comprobante;
import isw.sigcapbackend.model.Deuda;
import isw.sigcapbackend.model.enums.MetodoPago;
import isw.sigcapbackend.model.enums.TipoComprobante;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDate;

@Component
public class BoletaCreator implements ComprobanteCreator {

    @Override
    public TipoComprobante getTipoComprobante() {
        return TipoComprobante.BOLETA;
    }

    @Override
    public Comprobante crear(Deuda deuda, BigDecimal totalPagado, MetodoPago metodoPago,
                             String documentoCliente, LocalDate fechaEmision) {
        if (documentoCliente == null || !documentoCliente.matches("\\d{8}")) {
            throw new ReglaNegocioException("Para emitir una Boleta se requiere un DNI valido de 8 digitos.");
        }
        return Boleta.builder()
                .deuda(deuda)
                .fechaEmision(fechaEmision)
                .totalPagado(totalPagado)
                .tipo(TipoComprobante.BOLETA)
                .metodoPago(metodoPago)
                .dni(documentoCliente)
                .build();
    }
}