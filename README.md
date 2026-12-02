# SIGCAP Backend — CUS 2.1, CUS 4.0 y CUS 5.0

Backend en **Spring Boot 4.0.9** (Java 21 + PostgreSQL 15 + Spring Data JPA + Lombok + SpringDoc OpenAPI 3) para el **Sistema de Gestión de Citas y Atención Psicológica (SIGCAP)**, implementando:
- **CUS 2.1 Registrar Cita Médica** (incluye **CUS 2.3 Consultar Horarios**, **CUS 2.2 Generar Deuda**, reprogramación/cancelación de citas y CRUD completo de pacientes)
- **CUS 4.0 Procesar Pago y Comprobante** (incluye **CUS 4.1 Buscar Deuda**, con Factory Method para **Boleta** y **Factura**)
- **CUS 5.0 Derivar Cita a Consultorio** (validando pago cancelado según Restricción #8)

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

## Flujo rápido de prueba (CUS 2.1 -> CUS 4.1 -> CUS 4.0 -> CUS 5.0)
1. **Registrar cita (`POST /api/v1/citas`):**
```json
{
  "dniPaciente": "71234567",
  "idHorario": 1,
  "idSede": 1,
  "fechaCita": "2026-12-07",
  "horaInicio": "09:30:00",
  "motivoServicio": "Primera consulta psicologica",
  "prioridad": "NORMAL"
}
```
2. **Buscar deudas pendientes (`GET /api/v1/pagos/deudas/pendientes/71234567`)**
3. **Procesar pago (`POST /api/v1/pagos`):**
```json
{
  "idDeuda": 1,
  "montoRecibido": 200.00,
  "metodoPago": "EFECTIVO",
  "tipoComprobante": "BOLETA"
}
```
4. **Derivar cita a consultorio (`PATCH /api/v1/citas/1/derivar`)**

### Endpoints adicionales del ciclo de vida (CUS 2.1)
- **CRUD de Pacientes:** `GET /api/v1/pacientes`, `GET /api/v1/pacientes/{idPaciente}`, `GET /api/v1/pacientes/dni/{dni}`, `POST /api/v1/pacientes`, `PUT /api/v1/pacientes/{idPaciente}`, `DELETE /api/v1/pacientes/{idPaciente}`
- **Reprogramar cita pendiente de pago:** `PUT /api/v1/citas/{codigoCita}`
- **Cancelar cita pendiente de pago (anula deuda y libera horario):** `PATCH /api/v1/citas/{codigoCita}/cancelar` o `DELETE /api/v1/citas/{codigoCita}`

## Documentación de arquitectura y patrones
- [Arquitectura, correcciones y patrones (CUS 2.1, 4.0 y 5.0)](docs/ARQUITECTURA_Y_PATRONES_CUS21.md)
- [Diagrama de Clases UML (PlantUML)](docs/diagrama_clases_cus21.puml)
- [Formato Oficial](docs/262.CC341A.5PC.odt)