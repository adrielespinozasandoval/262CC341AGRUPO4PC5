package isw.sigcapbackend.factory;

import isw.sigcapbackend.exception.ReglaNegocioException;
import isw.sigcapbackend.model.Comprobante;
import isw.sigcapbackend.model.Deuda;
import isw.sigcapbackend.model.enums.MetodoPago;
import isw.sigcapbackend.model.enums.TipoComprobante;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

/**
 * Selector de creadores concretos (Factory Method + DIP via Spring IoC).
 */
@Component
public class ComprobanteFactory {

    private final Map<TipoComprobante, ComprobanteCreator> creators = new EnumMap<>(TipoComprobante.class);

    public ComprobanteFactory(List<ComprobanteCreator> creatorList) {
        for (ComprobanteCreator creator : creatorList) {
            creators.put(creator.getTipoComprobante(), creator);
        }
    }

    public Comprobante crearComprobante(TipoComprobante tipo, Deuda deuda, BigDecimal totalPagado,
                                        MetodoPago metodoPago, String documentoCliente, LocalDate fechaEmision) {
        ComprobanteCreator creator = creators.get(tipo);
        if (creator == null) {
            throw new ReglaNegocioException("Tipo de comprobante no soportado: " + tipo);
        }
        return creator.crear(deuda, totalPagado, metodoPago, documentoCliente, fechaEmision);
    }
}