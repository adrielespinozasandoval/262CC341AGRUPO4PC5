package isw.sigcapbackend.dto.request;

import isw.sigcapbackend.model.enums.MetodoPago;
import isw.sigcapbackend.model.enums.TipoComprobante;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ProcesarPagoRequestDTO {

    @NotNull(message = "El idDeuda es obligatorio.")
    private Long idDeuda;

    @NotNull(message = "El monto recibido es obligatorio.")
    @DecimalMin(value = "0.01", message = "El monto recibido debe ser mayor a 0.")
    private BigDecimal montoRecibido;

    @NotNull(message = "El metodo de pago es obligatorio.")
    private MetodoPago metodoPago;

    @NotNull(message = "El tipo de comprobante es obligatorio (BOLETA o FACTURA).")
    private TipoComprobante tipoComprobante;

    /**
     * Opcional para BOLETA (si se omite, se usa el DNI del paciente).
     * Obligatorio de 11 digitos para FACTURA.
     */
    private String documentoCliente;
}