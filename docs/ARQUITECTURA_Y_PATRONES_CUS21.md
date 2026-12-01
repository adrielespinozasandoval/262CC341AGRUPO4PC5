# Arquitectura y Patrones — SIGCAP Backend (CUS 2.1, CUS 4.0 y CUS 5.0)

## 1. Alcance
Este backend implementa en **Spring Boot 4.0.9 (Java 21, PostgreSQL 15, Lombok, SpringDoc OpenAPI 3)** los casos de uso troncales del flujo operativo de SIGCAP según el Documento de Arquitectura 4+1 (Grupo N° 4):
- **CUS 2.1 Registrar Cita Médica** (incluye **CUS 2.3 Consultar Horarios** `<<include>>` con cálculo de horas ocupadas por fecha, **CUS 2.2 Generar Deuda** `<<include>>` con IGV 18% según tipo de tarifa, reprogramación/cancelación de citas `EN_ESPERA_DE_PAGO` y CRUD de pacientes).
- **CUS 4.0 Procesar Pago y Comprobante** (incluye **CUS 4.1 Buscar Deuda** `<<include>>`, validación de monto y emisión polimórfica de `Boleta` o `Factura`).
- **CUS 5.0 Derivar Cita a Consultorio** (validación estricta de Restricción #8: solo deriva citas con deuda `CANCELADO`, pasa la cita a `EN_SALA` e indica consultorio y piso).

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
| `Comprobante` / `Boleta` / `Factura` | Herencia con PK compartida `numComprobante`. | Mapeada como `@Inheritance(strategy = InheritanceType.JOINED)` en `Comprobante` hacia `Boleta` y `Factura`, más `metodo_pago` requerido por ECUS 4.0. |
| *(Fuera de alcance actual)* | `Ticket` conservaba `idSolicitud` tras eliminarse `Solicitud`, e `HistoriaClinica` mantenía `dniPaciente`. | Documentado para los siguientes CUS (`CUS 1.1` y `CUS 3.0`). |

---

## 3. Cumplimiento de la Rúbrica PC4/PC5 (Patrones y Principios)

### I) Patrones Arquitectónicos (Obligatorio)
1. **Separación Modelo-Vista:** Los controladores REST (`isw.sigcapbackend.controller`) actúan como capa BFF/presentación JSON; las entidades (`model`), repositorios (`repository`), factorías (`factory`) y servicios (`service`, `facade`) no tienen acoplamiento con HTTP ni serialización web.

### IV) Principios de Diseño SOLID (Obligatorios)
2. **SRP:** Responsabilidades separadas en Entidades (`model`), Mappers (`mapper`), DTOs (`dto`), Repositorios (`repository`), Servicios por CUS (`service.impl`), Estrategias de tarifa (`service.strategy`), Factorías de comprobantes (`factory`), Fachada (`facade`), Observadores (`observer`) y Controladores (`controller`).
3. **OCP:** Extensible vía interfaces (`CalculadorMontoDeudaStrategy`, `ComprobanteCreator`, `CitaObservador`) sin modificar clases cerradas.
4. **LSP:** `Paciente` y `Medico` extienden `Persona` preservando su contrato; `Boleta` y `Factura` sustituyen a `Comprobante` mediante métodos polimórficos (`getDocumentoCliente()`, `getSerieCorrelativo()`); las implementaciones de servicios, estrategias y observadores respetan sus contratos.
5. **ISP:** Interfaces específicas y cohesivas (`HorarioConsultaService`, `CitaRegistroService`, `DeudaGeneracionService`, `CatalogoConsultaService`, `PacienteService`, `PagoComprobanteService`, `DerivacionCitaService`, `RegistroCitaFacade`).
6. **DIP:** Controladores, `RegistroCitaFacadeImpl` y servicios dependen de abstracciones (`<<interface>>`) inyectadas por constructor mediante Spring IoC.

### V) Patrones EAA de Martin Fowler (Obligatorios)
7. **Repository:** 10 repositorios Spring Data JPA en `isw.sigcapbackend.repository` (`PersonaRepository`, `PacienteRepository`, `MedicoRepository`, `EspecialidadRepository`, `SedeRepository`, `ConsultorioRepository`, `HorarioMedicoRepository`, `CitaRepository`, `DeudaRepository`, `ComprobanteRepository`).
8. **Model View Controller (MVC):** `CitaController`, `PacienteController`, `PagoController`, `HorarioMedicoController`, `DeudaController`, `CatalogoController` (`@RestController`) respondiendo DTOs JSON documentados con `@Schema` y Swagger UI (`/docs`).
9. **Data Transfer Object (DTO):** DTOs de entrada/salida (`dto/request`, `dto/response`) y mapeadores dedicados (`CatalogoMapper`, `HorarioMedicoMapper`, `CitaMapper`, `DeudaMapper`, `ComprobanteMapper`).
10. **Service Layer:** Servicios con límites transaccionales (`@Service`, `@Transactional`) que encapsulan la lógica de negocio de CUS 2.1, 2.2, 2.3, 4.0, 4.1 y 5.0.

### II y III) Patrones GRASP y GoF Adicionales
11. **(II — GRASP) Experto en Información** *(reforzado con Creador y Polimorfismo)*:
    - `HorarioMedico.estaDisponiblePara(fecha, hora)`, `correspondeADia(fecha)`, `contieneHora(hora)`
    - `Consultorio.obtenerEtiquetaUbicacion()`
    - `Cita.verificarCruce(fecha, hora)`, `puedeModificarseOCancelarse()`, `obtenerUbicacionConsultorio()`, `crearDeuda(...)` (GRASP Creador), `marcarPagada()`, `marcarEnSala()`, `marcarCancelada()`
    - `Deuda.estaPendiente()`, `estaCancelada()`, `marcarCancelado()`, `marcarAnulada()`, `actualizarCalculo(...)`
12. **(III — GoF Estructural) Facade:** `RegistroCitaFacade` / `RegistroCitaFacadeImpl` coordina de forma atómica CUS 2.3 + CUS 2.1 + CUS 2.2 + Observer.
13. **(III — GoF Comportamiento) Observer:** `CitaSujetoObservable`, `CitaObservador`, `CitaNotificadorSubject`, `AuditoriaCitaObservador` y `NotificacionCitaObservador`.
14. **(III — GoF Creacional) Factory Method:** `ComprobanteFactory`, `ComprobanteCreator`, `BoletaCreator` y `FacturaCreator` para emisión polimórfica de `Boleta` y `Factura` en CUS 4.0.
    *(Además se emplea GoF Builder con Lombok `@Builder`/`@SuperBuilder` y GoF Strategy con `CalculadorMontoDeudaStrategy`).*

---

## 4. Diagrama de Clases (Vista Lógica — CUS 2.1, 4.0 y 5.0)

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
        +puedeModificarseOCancelarse() boolean
        +obtenerUbicacionConsultorio() String
        +crearDeuda(...) Deuda
        +marcarPagada() void
        +marcarEnSala() void
        +marcarCancelada() void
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
        +estaCancelada() boolean
        +marcarCancelado() void
        +marcarAnulada() void
        +actualizarCalculo(...) void
    }
    class Comprobante {
        <<abstract>>
        -Long numComprobante
        -Deuda deuda
        -LocalDate fechaEmision
        -BigDecimal totalPagado
        -TipoComprobante tipo
        -MetodoPago metodoPago
        +getDocumentoCliente()* String
        +getSerieCorrelativo()* String
    }
    class Boleta {
        -String dni
    }
    class Factura {
        -String ruc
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
    Deuda "1" --> "0..1" Comprobante
    Comprobante <|-- Boleta
    Comprobante <|-- Factura
```

---

## 5. Endpoints REST Implementados

Base URL local: `http://localhost:8080` · Swagger UI: `http://localhost:8080/docs`

| Método | Ruta | Caso de Uso | Descripción |
|---|---|---|---|
| `GET` | `/api/v1/catalogos/sedes` | Apoyo CUS 2.1 | Lista sedes con sus consultorios. |
| `GET` | `/api/v1/catalogos/especialidades` | Apoyo CUS 2.1 | Lista especialidades y tarifa base. |
| `GET` | `/api/v1/catalogos/medicos?idEspecialidad=` | Apoyo CUS 2.1 | Lista médicos (opcional por especialidad). |
| `GET` | `/api/v1/catalogos/pacientes/dni/{dni}` | Apoyo CUS 2.1 | Busca paciente validado por DNI. |
| `GET` | `/api/v1/pacientes` | Apoyo CUS 2.1 | Lista todos los pacientes registrados. |
| `GET` | `/api/v1/pacientes/{idPaciente}` | Apoyo CUS 2.1 | Obtiene un paciente por su ID. |
| `GET` | `/api/v1/pacientes/dni/{dni}` | Apoyo CUS 2.1 | Busca un paciente por su DNI. |
| `POST` | `/api/v1/pacientes` | Apoyo CUS 2.1 | Registra un nuevo paciente validando DNI único. |
| `PUT` | `/api/v1/pacientes/{idPaciente}` | Apoyo CUS 2.1 | Actualiza los datos de un paciente existente. |
| `DELETE` | `/api/v1/pacientes/{idPaciente}` | Apoyo CUS 2.1 | Elimina un paciente sin citas registradas. |
| `GET` | `/api/v1/horarios/disponibles` | **CUS 2.3** | Filtra bloques disponibles y lista `horasOcupadas` si se envía `fecha`. |
| `GET` | `/api/v1/horarios/{idHorario}/disponibilidad` | **CUS 2.3** | Verifica disponibilidad y cruces para `fecha` y `horaInicio`. |
| `POST` | `/api/v1/citas` | **CUS 2.1 (+ 2.3 + 2.2)** | Registra cita médica, valida cruces y genera deuda con IGV (18%). |
| `GET` | `/api/v1/citas` | CUS 2.1 | Lista todas las citas médicas registradas. |
| `GET` | `/api/v1/citas/pendientes-derivacion` | **CUS 5.0** | Lista citas en estado `PAGADA` listas para derivar a consultorio. |
| `GET` | `/api/v1/citas/{codigoCita}` | CUS 2.1 | Obtiene detalle de una cita por código. |
| `GET` | `/api/v1/citas/paciente/{dni}` | CUS 2.1 | Lista citas de un paciente por DNI. |
| `PUT` | `/api/v1/citas/{codigoCita}` | **CUS 2.1 (+ 2.3 + 2.2)** | Reprograma una cita `EN_ESPERA_DE_PAGO`, valida cruces y recalcula deuda. |
| `PATCH` | `/api/v1/citas/{codigoCita}/cancelar` | **CUS 2.1 (+ 2.2)** | Cancela cita `EN_ESPERA_DE_PAGO`, anula deuda (`ANULADO`) y libera horario. |
| `DELETE` | `/api/v1/citas/{codigoCita}` | **CUS 2.1 (+ 2.2)** | Equivalente REST DELETE para cancelación lógica de cita pendiente. |
| `PATCH` | `/api/v1/citas/{codigoCita}/derivar` | **CUS 5.0** | Valida deuda `CANCELADO`, pasa cita a `EN_SALA` e indica consultorio/piso. |
| `GET` | `/api/v1/deudas/{idDeuda}` | **CUS 2.2 / 4.1** | Consulta una deuda por su ID. |
| `GET` | `/api/v1/deudas/cita/{codigoCita}` | **CUS 2.2** | Consulta la deuda generada para una cita. |
| `GET` | `/api/v1/deudas/paciente/{dni}` | **CUS 2.2** | Lista las deudas generadas de un paciente. |
| `GET` | `/api/v1/pagos/deudas/pendientes/{dni}` | **CUS 4.1** | Lista deudas `POR_CANCELAR` de un paciente y calcula sumatoria total. |
| `POST` | `/api/v1/pagos` | **CUS 4.0** | Procesa pago, cancela deuda, marca cita `PAGADA` y emite `BOLETA` o `FACTURA`. |
| `GET` | `/api/v1/pagos/comprobantes` | **CUS 4.0** | Lista todos los comprobantes emitidos. |
| `GET` | `/api/v1/pagos/comprobantes/{numComprobante}` | **CUS 4.0** | Obtiene detalle de un comprobante por número. |
| `GET` | `/api/v1/pagos/comprobantes/paciente/{dni}` | **CUS 4.0** | Lista los comprobantes emitidos de un paciente por DNI. |
