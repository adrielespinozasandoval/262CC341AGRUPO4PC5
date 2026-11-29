package isw.sigcapbackend.service.strategy;

import isw.sigcapbackend.model.enums.TipoTarifa;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;

@Component
public class CalculoTarifaPreferenteIGVStrategy implements CalculadorMontoDeudaStrategy {

    private static final BigDecimal FACTOR_PREFERENTE = new BigDecimal("1.15");

    @Override
    public TipoTarifa getTipoTarifa() {
        return TipoTarifa.PREFERENTE;
    }

    @Override
    public ResultadoCalculoDeuda calcular(BigDecimal tarifaBase) {
        BigDecimal subtotal = tarifaBase.multiply(FACTOR_PREFERENTE).setScale(2, RoundingMode.HALF_UP);
        BigDecimal igv = subtotal.multiply(TASA_IGV).setScale(2, RoundingMode.HALF_UP);
        BigDecimal montoTotal = subtotal.add(igv).setScale(2, RoundingMode.HALF_UP);
        return new ResultadoCalculoDeuda(subtotal, igv, montoTotal, "Tarifa Preferente (+15%) + IGV 18%");
    }
}
