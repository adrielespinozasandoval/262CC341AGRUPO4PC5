# Arquitectura y Patrones — SIGCAP Backend (CUS 2.1 Registrar Cita Médica)

## 1. Alcance
Este backend implementa en **Spring Boot 4.0.9 (Java 21, PostgreSQL 15, Lombok, SpringDoc OpenAPI 3)** el flujo del caso de uso **CUS 2.1 Registrar Cita Médica**, integrando sus dos casos de uso incluidos:
- **CUS 2.3 Consultar Horarios (`<<include>>`)**: consulta de bloques disponibles por especialidad, médico, sede y fecha, y verificación de cruces de médico, consultorio y paciente.
- **CUS 2.1 Registrar Cita Médica**: registro de la cita médica en estado `EN_ESPERA_DE_PAGO`.
- **CUS 2.2 Generar Deuda (`<<include>>`)**: cálculo de tarifa base + IGV (18%) mediante estrategia polimórfica según prioridad/tipo de tarifa (`NORMAL`, `PREFERENTE`, `CONVENIO`) y creación automática de la deuda en estado `POR_CANCELAR`.

---

## 2. Correcciones Aplicadas sobre los Diagramas Adjuntos (Diseño y BD)

Al contrastar el Documento de Arquitectura 4+1 con las dos imágenes corregidas de Clases de Diseño y Modelo Relacional (`<<PK>>`/`<<FK>>`), se resolvieron los errores menores residuales:

| Elemento | Hallazgo en los diagramas adjuntos | Corrección implementada |
|---|---|---|
| `Persona` | Tenía copiados por error los métodos `+ Paciente()`, `+ Buscar(): Paciente` y `+ Asociar(): Paciente`. | Se limpiaron; `Persona` conserva únicamente atributos comunes y `getNombreCompleto()`, mientras `Paciente` y `Medico` heredan con estrategia `JOINED` respetando **LSP**. |
| `Persona.dni` | Tipado como `Long` (aunque `Boleta` usaba `String`). | Tipado como `String` (`VARCHAR(8) UNIQUE NOT NULL`) para preservar ceros iniciales en DNI peruanos. |
| `Medico -> Especialidad` | La relación `Médico 1..* --tiene--> 1 Especialidad` existía, pero faltaba la columna `<<FK>> idEspecialidad` en la caja `Médico`. | Agregada columna `id_especialidad` FK `NOT NULL` en `medico` y `@ManyToOne` en `Medico.java`. |
| `HorarioMedico` y `Cita` | Conservaban `dniPsicologo: Long` y `dniPaciente: Long` como FKs heredadas de la versión previa sin `Persona`. | Corregidas a `id_medico` (`FK -> medico.id_medico`) e `id_paciente` (`FK -> paciente.id_paciente`). |
| Tarifa para CUS 2.2 | El DSD de CUS 2.2 consulta tarifa por especialidad y calcula IGV (18%), pero no figuraba el atributo en `Especialidad`. | Agregado `tarifa_base NUMERIC(10,2)` en `Especialidad` y desglose `subtotal`, `igv`, `monto_total` en `Deuda`. |
| *(Fuera de alcance CUS 2.1)* | `Ticket` conservaba `idSolicitud` tras eliminarse `Solicitud`, e `HistoriaClinica` mantenía `dniPaciente`. | Documentado para los siguientes CUS (`CUS 1.1` y `CUS 3.0`), fuera del alcance de `CUS 2.1`. |

---

## 3. Patrones y principios

### I) Patrones Arquitectónicos (Obligatorio — 1/13)
1. **Separación Modelo-Vista:** Los controladores REST (`isw.sigcapbackend.controller`) actúan como capa BFF/presentación JSON; las entidades (`model`), repositorios (`repository`) y servicios (`service`, `facade`) no tienen acoplamiento con HTTP, `ResponseEntity` ni serialización web.

### IV) Principios de Diseño SOLID (Obligatorios — 5/13)
2. **SRP (Single Responsibility Principle):** Cada clase tiene una única razón de cambio: entidades de dominio (`model`), mappers (`mapper`), DTOs (`dto`), acceso a datos (`repository`), reglas por caso de uso (`service.impl`), estrategias de tarifa (`service.strategy`), orquestación (`facade`), notificación (`observer`) y endpoints (`controller`).
3. **OCP (Open/Closed Principle):** Nuevos tipos de tarifa o nuevos observadores se agregan creando nuevas implementaciones de `CalculadorMontoDeudaStrategy` o `CitaObservador` sin modificar `DeudaGeneracionServiceImpl` ni `CitaNotificadorSubject`.
4. **LSP (Liskov Substitution Principle):** `Paciente` y `Medico` extienden `Persona` preservando su contrato; todas las implementaciones de `CalculadorMontoDeudaStrategy`, `CitaObservador` e interfaces de servicio son sustituibles sin lanzar excepciones inesperadas ni romper invariantes.
5. **ISP (Interface Segregation Principle):** Interfaces específicas y cohesivas (`HorarioConsultaService`, `CitaRegistroService`, `DeudaGeneracionService`, `CatalogoConsultaService`, `RegistroCitaFacade`) en lugar de una interfaz monolítica.
6. **DIP (Dependency Inversion Principle):** Controladores, `RegistroCitaFacadeImpl` y servicios dependen de abstracciones (`<<interface>>`) inyectadas por constructor mediante Spring IoC.

### V) Patrones EAA de Martin Fowler (Obligatorios — 4/13)
7. **Repository:** `PacienteRepository`, `MedicoRepository`, `EspecialidadRepository`, `SedeRepository`, `ConsultorioRepository`, `HorarioMedicoRepository`, `CitaRepository` y `DeudaRepository` (`@Repository` + `JpaRepository`).
8. **Model View Controller (MVC):** `CitaController`, `HorarioMedicoController`, `DeudaController`, `CatalogoController` (`@RestController`) coordinando el flujo hacia el modelo y respondiendo DTOs JSON (y documentación interactiva en Swagger UI `/docs`).
9. **Data Transfer Object (DTO):** DTOs de entrada/salida (`dto/request`, `dto/response`) y mapeadores dedicados (`CatalogoMapper`, `HorarioMedicoMapper`, `CitaMapper`, `DeudaMapper`) siguiendo `UserDTO`/`UserMapper` de `262CC341ProjectDesignPatterns`.
10. **Service Layer:** Servicios de aplicación con límites transaccionales (`@Service`, `@Transactional`) que encapsulan la lógica de negocio de CUS 2.1, 2.2 y 2.3.

### II y III) 3 Patrones Adicionales Elegidos (13/13)
11. **(II — GRASP) Experto en Información** *(reforzado con Creador y Polimorfismo)*:
    - `HorarioMedico.estaDisponiblePara(fecha, hora)`, `correspondeADia(fecha)`, `contieneHora(hora)`
    - `Consultorio.obtenerEtiquetaUbicacion()`
    - `Cita.verificarCruce(fecha, hora)`, `obtenerUbicacionConsultorio()`, `crearDeuda(...)` (GRASP Creador)
    - `Deuda.estaPendiente()`, `marcarCancelado()`
12. **(III — GoF Estructural) Facade:** `RegistroCitaFacade` / `RegistroCitaFacadeImpl` expone un único punto de entrada transaccional (`registrarCitaMedica`) que oculta la coordinación entre `PacienteRepository`, `HorarioConsultaService`, `CitaRegistroService`, `DeudaGeneracionService` y `CitaSujetoObservable`.
13. **(III — GoF Comportamiento) Observer:** `CitaSujetoObservable`, `CitaObservador`, `CitaNotificadorSubject`, `AuditoriaCitaObservador` y `NotificacionCitaObservador` desacoplan los efectos secundarios (auditoría y notificación al paciente) del flujo principal de registro.
    *(Además se emplea GoF Builder mediante Lombok `@Builder`/`@SuperBuilder` y GoF Strategy mediante `CalculadorMontoDeudaStrategy`).*

---

## 4. Diagrama de Clases (Vista Lógica — CUS 2.1)

El archivo fuente UML se encuentra en [`diagrama_clases_cus21.puml`](diagrama_clases_cus21.puml).

```mermaid
classDiagram
    class Persona {
        -Long idPersona
        -String dni
        -String nombres
        -String apellidos
        -String telefono
        -TipoPersona tipo
        +getNombreCompleto() String
    }
    class Paciente
    class Medico {
        -Especialidad especialidad
    }
    class Especialidad {
        -Long idEspecialidad
        -String nombre
        -String descripcion
        -BigDecimal tarifaBase
    }
    class Sede {
        -Long idSede
        -String nombre
        -String direccion
        -String telefono
    }
    class Consultorio {
        -Long idConsultorio
        -Sede sede
        -Integer numero
        -Integer piso
        +obtenerEtiquetaUbicacion() String
    }
    class HorarioMedico {
        -Long idHorario
        -Medico medico
        -Consultorio consultorio
        -DiaSemana dia
        -LocalTime horaInicio
        -LocalTime horaFin
        -Boolean disponible
        +estaDisponiblePara(LocalDate, LocalTime) boolean
    }
    class Cita {
        -Long codigoCita
        -Paciente paciente
        -Medico medico
        -HorarioMedico horarioMedico
        -LocalDate fechaCita
        -LocalTime horaInicio
        -String motivoServicio
        -TipoTarifa prioridad
        -EstadoCita estadoActual
        +verificarCruce(LocalDate, LocalTime) boolean
        +obtenerUbicacionConsultorio() String
        +crearDeuda(...) Deuda
    }
    class Deuda {
        -Long idDeuda
        -Cita cita
        -String concepto
        -BigDecimal subtotal
        -BigDecimal igv
        -BigDecimal montoTotal
        -EstadoDeuda estadoActual
        +estaPendiente() boolean
    }

    Persona <|-- Paciente
    Persona <|-- Medico
    Medico --> Especialidad
    Sede *-- Consultorio
    Medico --> HorarioMedico
    Consultorio <-- HorarioMedico
    Paciente --> Cita
    Medico --> Cita
    HorarioMedico <-- Cita
    Cita "1" --> "1" Deuda
```

---

## 5. Endpoints REST del Caso de Uso CUS 2.1

Base URL local: `http://localhost:8080` · Swagger UI: `http://localhost:8080/docs`

| Método | Ruta | Caso de Uso | Descripción |
|---|---|---|---|
| `GET` | `/api/v1/catalogos/sedes` | Apoyo CUS 2.1 | Lista sedes con sus consultorios. |
| `GET` | `/api/v1/catalogos/especialidades` | Apoyo CUS 2.1 | Lista especialidades y tarifa base. |
| `GET` | `/api/v1/catalogos/medicos?idEspecialidad=` | Apoyo CUS 2.1 | Lista médicos (opcional por especialidad). |
| `GET` | `/api/v1/catalogos/pacientes/dni/{dni}` | Apoyo CUS 2.1 | Busca paciente validado por DNI. |
| `GET` | `/api/v1/horarios/disponibles` | **CUS 2.3** | Filtra bloques disponibles (`idEspecialidad`, `idMedico`, `idSede`, `fecha`). |
| `GET` | `/api/v1/horarios/{idHorario}/disponibilidad` | **CUS 2.3** | Verifica disponibilidad y cruces para `fecha` y `horaInicio`. |
| `POST` | `/api/v1/citas` | **CUS 2.1 (+ 2.3 + 2.2)** | Registra cita médica, valida cruces y genera deuda con IGV (18%). |
| `GET` | `/api/v1/citas` | CUS 2.1 | Lista todas las citas médicas registradas. |
| `GET` | `/api/v1/citas/{codigoCita}` | CUS 2.1 | Obtiene detalle de una cita por código. |
| `GET` | `/api/v1/citas/paciente/{dni}` | CUS 2.1 | Lista citas de un paciente por DNI. |
| `GET` | `/api/v1/deudas/cita/{codigoCita}` | **CUS 2.2** | Consulta la deuda generada para una cita. |
| `GET` | `/api/v1/deudas/paciente/{dni}` | **CUS 2.2** | Lista las deudas generadas de un paciente. |
