package isw.sigcapbackend.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ApiErrorResponseDTO {
    @Schema(description = "Fecha y hora del error", example = "2026-12-01T10:15:30")
    private LocalDateTime timestamp;
    @Schema(description = "Codigo de estado HTTP", example = "400")
    private int status;
    @Schema(description = "Descripcion corta del estado HTTP", example = "Bad Request")
    private String error;
    @Schema(description = "Mensaje descriptivo del error", example = "Error de validacion en los datos de entrada.")
    private String mensaje;
    @Schema(description = "Ruta del endpoint que genero el error", example = "/api/v1/citas")
    private String path;
    @Schema(description = "Lista de detalles adicionales o campos invalidos")
    private List<String> detalles;
}
