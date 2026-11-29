package isw.sigcapbackend.service.strategy;

import isw.sigcapbackend.model.enums.TipoTarifa;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;

@Component
public class CalculoTarifaNormalIGVStrategy implements CalculadorMontoDeudaStrategy {

    @Override
    public TipoTarifa getTipoTarifa() {
        return TipoTarifa.NORMAL;
    }

    @Override
    public ResultadoCalculoDeuda calcular(BigDecimal tarifaBase) {
        BigDecimal subtotal = tarifaBase.setScale(2, RoundingMode.HALF_UP);
        BigDecimal igv = subtotal.multiply(TASA_IGV).setScale(2, RoundingMode.HALF_UP);
        BigDecimal montoTotal = subtotal.add(igv).setScale(2, RoundingMode.HALF_UP);
        return new ResultadoCalculoDeuda(subtotal, igv, montoTotal, "Tarifa Normal + IGV 18%");
    }
}
