package isw.sigcapbackend.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI sigcapOpenApi() {
        return new OpenAPI()
                .info(new Info()
                        .title("SIGCAP Backend API - PC5 (CUS 2.1, CUS 4.0 y CUS 5.0)")
                        .version("2.0.0")
                        .description("API REST del Sistema de Gestion de Citas y Atencion Psicologica (SIGCAP). "
                                + "Implementa CUS 2.1 Registrar, Reprogramar y Cancelar Cita Medica "
                                + "(incluye gestion CRUD de pacientes, CUS 2.2 Generar Deuda y CUS 2.3 Consultar Horarios), "
                                + "CUS 4.0 Procesar Pago y Comprobante (incluye CUS 4.1 Buscar Deuda) y "
                                + "CUS 5.0 Derivar Cita a Consultorio.")
                        .contact(new Contact()
                                .name("Grupo N° 4 - UNI FC CC (CC341)")
                                .email("soporte@clinicapsi.pe")));
    }
}