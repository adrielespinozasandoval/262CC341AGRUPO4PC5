package isw.sigcapbackend.factory;

import isw.sigcapbackend.model.Comprobante;
import isw.sigcapbackend.model.Deuda;
import isw.sigcapbackend.model.enums.MetodoPago;
import isw.sigcapbackend.model.enums.TipoComprobante;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Interfaz Creator del patron GoF Factory Method para emitir comprobantes (CUS 4.0).
 * Aplica OCP, DIP y Polimorfismo GRASP.
 */
public interface ComprobanteCreator {

    TipoComprobante getTipoComprobante();

    Comprobante crear(Deuda deuda, BigDecimal totalPagado, MetodoPago metodoPago,
                      String documentoCliente, LocalDate fechaEmision);
}