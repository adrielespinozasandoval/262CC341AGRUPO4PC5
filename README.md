# SIGCAP Backend — CUS 2.1 Registrar Cita Médica

Backend en **Spring Boot 4.0.9** (Java 21 + PostgreSQL 15 + Spring Data JPA + Lombok + SpringDoc OpenAPI) para el **Sistema de Gestión de Citas y Atención Psicológica (SIGCAP)**, implementado para el caso de uso **CUS 2.1 Registrar Cita Médica** (incluye **CUS 2.3 Consultar Horarios** y **CUS 2.2 Generar Deuda**).

## Requisitos
- **JDK 21+** (probado con JDK 24 estableciendo `JAVA_HOME`)
- **PostgreSQL 15** con una base de datos llamada `sigcap`

## Configuración rápida
1. Crear la base de datos en PostgreSQL:
   ```sql
   CREATE DATABASE sigcap;
   ```
2. Verificar o ajustar el archivo `.env` en la raíz del proyecto (ver `.env.example`):
   ```properties
   SPRING_DATASOURCE_URL=jdbc:postgresql://localhost:5432/sigcap
   SPRING_DATASOURCE_USERNAME=postgres
   SPRING_DATASOURCE_PASSWORD=123456
   SPRING_DATASOURCE_DB=sigcap
   ```
   Al iniciar la aplicación, Spring ejecuta automáticamente [schema.sql](src/main/resources/schema.sql) y [data.sql](src/main/resources/data.sql).

## Ejecución y pruebas
```powershell
$env:JAVA_HOME = "C:\Program Files\Java\jdk-24"
.\mvnw.cmd test
.\mvnw.cmd spring-boot:run
```

- **Swagger UI:** `http://localhost:8080/docs`
- **OpenAPI JSON:** `http://localhost:8080/v3/api-docs`

## Ejemplo de solicitud `POST /api/v1/citas`
```json
{
  "dniPaciente": "71234567",
  "idHorario": 1,
  "idSede": 1,
  "fechaCita": "2026-11-23",
  "horaInicio": "09:30:00",
  "motivoServicio": "Primera consulta psicologica",
  "prioridad": "NORMAL"
}
```

## Documentación de arquitectura y patrones
- [Arquitectura, correcciones y los 13 patrones](docs/ARQUITECTURA_Y_PATRONES_CUS21.md)
- [Diagrama de Clases UML (PlantUML)](docs/diagrama_clases_cus21.puml)
