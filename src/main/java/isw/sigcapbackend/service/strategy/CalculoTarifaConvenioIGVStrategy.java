package isw.sigcapbackend.service.strategy;

import isw.sigcapbackend.model.enums.TipoTarifa;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;

@Component
public class CalculoTarifaConvenioIGVStrategy implements CalculadorMontoDeudaStrategy {

    private static final BigDecimal FACTOR_CONVENIO = new BigDecimal("0.80");

    @Override
    public TipoTarifa getTipoTarifa() {
        return TipoTarifa.CONVENIO;
    }

    @Override
    public ResultadoCalculoDeuda calcular(BigDecimal tarifaBase) {
        BigDecimal subtotal = tarifaBase.multiply(FACTOR_CONVENIO).setScale(2, RoundingMode.HALF_UP);
        BigDecimal igv = subtotal.multiply(TASA_IGV).setScale(2, RoundingMode.HALF_UP);
        BigDecimal montoTotal = subtotal.add(igv).setScale(2, RoundingMode.HALF_UP);
        return new ResultadoCalculoDeuda(subtotal, igv, montoTotal, "Tarifa Convenio (-20%) + IGV 18%");
    }
}
