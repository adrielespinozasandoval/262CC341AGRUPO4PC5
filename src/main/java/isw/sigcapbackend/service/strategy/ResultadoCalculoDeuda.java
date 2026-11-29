package isw.sigcapbackend.service.strategy;

import java.math.BigDecimal;

public record ResultadoCalculoDeuda(
        BigDecimal subtotal,
        BigDecimal igv,
        BigDecimal montoTotal,
        String detalleCalculo
) {
}
