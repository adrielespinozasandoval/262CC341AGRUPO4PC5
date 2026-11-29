package isw.sigcapbackend.unit;

import isw.sigcapbackend.model.enums.TipoTarifa;
import isw.sigcapbackend.service.strategy.CalculadorMontoDeudaStrategy;
import isw.sigcapbackend.service.strategy.CalculoTarifaConvenioIGVStrategy;
import isw.sigcapbackend.service.strategy.CalculoTarifaNormalIGVStrategy;
import isw.sigcapbackend.service.strategy.CalculoTarifaPreferenteIGVStrategy;
import isw.sigcapbackend.service.strategy.ResultadoCalculoDeuda;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;

class CalculadorMontoDeudaStrategyTest {

    @Test
    void tarifaNormalCalculaExactamente150ConIGV() {
        CalculadorMontoDeudaStrategy strategy = new CalculoTarifaNormalIGVStrategy();
        ResultadoCalculoDeuda resultado = strategy.calcular(new BigDecimal("127.12"));

        assertEquals(TipoTarifa.NORMAL, strategy.getTipoTarifa());
        assertEquals(new BigDecimal("127.12"), resultado.subtotal());
        assertEquals(new BigDecimal("22.88"), resultado.igv());
        assertEquals(new BigDecimal("150.00"), resultado.montoTotal());
    }

    @Test
    void tarifaPreferenteAplicaRecargo15YCalculaIGV() {
        CalculadorMontoDeudaStrategy strategy = new CalculoTarifaPreferenteIGVStrategy();
        ResultadoCalculoDeuda resultado = strategy.calcular(new BigDecimal("100.00"));

        assertEquals(TipoTarifa.PREFERENTE, strategy.getTipoTarifa());
        assertEquals(new BigDecimal("115.00"), resultado.subtotal());
        assertEquals(new BigDecimal("20.70"), resultado.igv());
        assertEquals(new BigDecimal("135.70"), resultado.montoTotal());
    }

    @Test
    void tarifaConvenioAplicaDescuento20YCalculaIGV() {
        CalculadorMontoDeudaStrategy strategy = new CalculoTarifaConvenioIGVStrategy();
        ResultadoCalculoDeuda resultado = strategy.calcular(new BigDecimal("100.00"));

        assertEquals(TipoTarifa.CONVENIO, strategy.getTipoTarifa());
        assertEquals(new BigDecimal("80.00"), resultado.subtotal());
        assertEquals(new BigDecimal("14.40"), resultado.igv());
        assertEquals(new BigDecimal("94.40"), resultado.montoTotal());
    }
}
