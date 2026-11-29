package isw.sigcapbackend.service.strategy;

import isw.sigcapbackend.model.enums.TipoTarifa;

import java.math.BigDecimal;

/**
 * Estrategia polimorfica para el calculo del monto de deuda con IGV (CUS 2.2).
 * Aplica OCP, LSP, ISP, DIP y Polimorfismo GRASP.
 */
public interface CalculadorMontoDeudaStrategy {
    BigDecimal TASA_IGV = new BigDecimal("0.18");

    TipoTarifa getTipoTarifa();

    ResultadoCalculoDeuda calcular(BigDecimal tarifaBase);
}
