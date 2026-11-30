package isw.sigcapbackend.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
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

    @Schema(description = "ID de la deuda pendiente a cancelar", example = "1")
    @NotNull(message = "El idDeuda es obligatorio.")
    private Long idDeuda;

    @Schema(description = "Monto entregado por el paciente en caja", example = "200.00")
    @NotNull(message = "El monto recibido es obligatorio.")
    @DecimalMin(value = "0.01", message = "El monto recibido debe ser mayor a 0.")
    private BigDecimal montoRecibido;

    @Schema(description = "Metodo de pago utilizado", example = "EFECTIVO")
    @NotNull(message = "El metodo de pago es obligatorio.")
    private MetodoPago metodoPago;

    @Schema(description = "Tipo de comprobante a emitir", example = "BOLETA")
    @NotNull(message = "El tipo de comprobante es obligatorio (BOLETA o FACTURA).")
    private TipoComprobante tipoComprobante;

    @Schema(description = "DNI (8 digitos, opcional en BOLETA) o RUC (11 digitos, obligatorio en FACTURA)", example = "71234567")
    private String documentoCliente;
}