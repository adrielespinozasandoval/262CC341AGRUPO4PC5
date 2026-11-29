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
                        .title("SIGCAP Backend API - CUS 2.1 Registrar Cita Medica")
                        .version("1.0.0")
                        .description("API REST del Sistema de Gestion de Citas y Atencion Psicologica (SIGCAP) "
                                + "enfocada en el caso de uso CUS 2.1 Registrar Cita Medica, incluyendo "
                                + "CUS 2.3 Consultar Horarios y CUS 2.2 Generar Deuda.")
                        .contact(new Contact()
                                .name("Grupo N° 4 - UNI FC CC (CC341)")
                                .email("soporte@clinicapsi.pe")));
    }
}
