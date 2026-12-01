package isw.sigcapbackend.integration;

import isw.sigcapbackend.model.Consultorio;
import isw.sigcapbackend.model.Especialidad;
import isw.sigcapbackend.model.HorarioMedico;
import isw.sigcapbackend.model.Medico;
import isw.sigcapbackend.model.Paciente;
import isw.sigcapbackend.model.Sede;
import isw.sigcapbackend.model.enums.DiaSemana;
import isw.sigcapbackend.model.enums.TipoPersona;
import isw.sigcapbackend.repository.CitaRepository;
import isw.sigcapbackend.repository.ComprobanteRepository;
import isw.sigcapbackend.repository.ConsultorioRepository;
import isw.sigcapbackend.repository.DeudaRepository;
import isw.sigcapbackend.repository.EspecialidadRepository;
import isw.sigcapbackend.repository.HorarioMedicoRepository;
import isw.sigcapbackend.repository.MedicoRepository;
import isw.sigcapbackend.repository.PacienteRepository;
import isw.sigcapbackend.repository.SedeRepository;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

import java.math.BigDecimal;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.temporal.TemporalAdjusters;

import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.not;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@ActiveProfiles("test")
class PacienteYCicloCitaIntegrationTest {

    @Autowired
    private WebApplicationContext webApplicationContext;
    @Autowired
    private ComprobanteRepository comprobanteRepository;
    @Autowired
    private DeudaRepository deudaRepository;
    @Autowired
    private CitaRepository citaRepository;
    @Autowired
    private HorarioMedicoRepository horarioMedicoRepository;
    @Autowired
    private ConsultorioRepository consultorioRepository;
    @Autowired
    private SedeRepository sedeRepository;
    @Autowired
    private MedicoRepository medicoRepository;
    @Autowired
    private PacienteRepository pacienteRepository;
    @Autowired
    private EspecialidadRepository especialidadRepository;

    private MockMvc mockMvc;
    private Sede sedeCentro;
    private HorarioMedico horarioLunes;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.webAppContextSetup(webApplicationContext).build();
        limpiarBaseDeDatos();

        sedeCentro = sedeRepository.save(Sede.builder()
                .nombre("Sede Lima Centro")
                .direccion("Av. Garcilaso 1240")
                .telefono("01-3304500")
                .build());

        Consultorio consultorio = consultorioRepository.save(Consultorio.builder()
                .sede(sedeCentro)
                .numero(3)
                .piso(2)
                .build());

        Especialidad especialidad = especialidadRepository.save(Especialidad.builder()
                .nombre("Ansiedad y Estres")
                .descripcion("Terapia cognitivo-conductual")
                .tarifaBase(new BigDecimal("127.12"))
                .build());

        Medico medico = medicoRepository.save(Medico.builder()
                .dni("40123456")
                .nombres("Adriel")
                .apellidos("Mendoza")
                .telefono("987654321")
                .tipo(TipoPersona.MEDICO)
                .especialidad(especialidad)
                .build());

        pacienteRepository.save(Paciente.builder()
                .dni("71234567")
                .nombres("Juan")
                .apellidos("Perez")
                .telefono("999000111")
                .tipo(TipoPersona.PACIENTE)
                .build());

        pacienteRepository.save(Paciente.builder()
                .dni("07451234")
                .nombres("Maria")
                .apellidos("Gonzalez")
                .telefono("999222333")
                .tipo(TipoPersona.PACIENTE)
                .build());

        horarioLunes = horarioMedicoRepository.save(HorarioMedico.builder()
                .medico(medico)
                .consultorio(consultorio)
                .dia(DiaSemana.LUNES)
                .horaInicio(LocalTime.of(9, 0))
                .horaFin(LocalTime.of(13, 0))
                .disponible(true)
                .build());
    }

    @AfterEach
    void tearDown() {
        limpiarBaseDeDatos();
    }

    private void limpiarBaseDeDatos() {
        comprobanteRepository.deleteAll();
        deudaRepository.deleteAll();
        citaRepository.deleteAll();
        horarioMedicoRepository.deleteAll();
        consultorioRepository.deleteAll();
        sedeRepository.deleteAll();
        medicoRepository.deleteAll();
        pacienteRepository.deleteAll();
        especialidadRepository.deleteAll();
    }

    @Test
    void crudCompletoDePacienteIncluyendoValidacionesYBloqueoConCitas() throws Exception {
        // CREATE
        String crearPayload = """
                {
                  "dni": "74561234",
                  "nombres": "Lucia",
                  "apellidos": "Ramirez",
                  "telefono": "987111222"
                }
                """;
        mockMvc.perform(post("/api/v1/pacientes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(crearPayload))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.dni").value("74561234"))
                .andExpect(jsonPath("$.nombreCompleto").value("Lucia Ramirez"));

        Long idLucia = pacienteRepository.findByDni("74561234").orElseThrow().getIdPersona();

        // READ (list, by id, by dni)
        mockMvc.perform(get("/api/v1/pacientes"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(3));

        mockMvc.perform(get("/api/v1/pacientes/" + idLucia))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nombres").value("Lucia"));

        mockMvc.perform(get("/api/v1/pacientes/dni/74561234"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.idPaciente").value(idLucia));

        // UPDATE
        String actualizarPayload = """
                {
                  "dni": "74561234",
                  "nombres": "Lucia Elena",
                  "apellidos": "Ramirez Torres",
                  "telefono": "987333444"
                }
                """;
        mockMvc.perform(put("/api/v1/pacientes/" + idLucia)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(actualizarPayload))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nombreCompleto").value("Lucia Elena Ramirez Torres"))
                .andExpect(jsonPath("$.telefono").value("987333444"));

        // Rechazar DNI duplicado de otro paciente y de medico
        String dniDuplicadoPaciente = """
                {
                  "dni": "71234567",
                  "nombres": "Duplicado",
                  "apellidos": "Test"
                }
                """;
        mockMvc.perform(post("/api/v1/pacientes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(dniDuplicadoPaciente))
                .andExpect(status().isBadRequest());

        String dniDuplicadoMedico = """
                {
                  "dni": "40123456",
                  "nombres": "Duplicado",
                  "apellidos": "Medico"
                }
                """;
        mockMvc.perform(put("/api/v1/pacientes/" + idLucia)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(dniDuplicadoMedico))
                .andExpect(status().isBadRequest());

        // DELETE sin citas asociadas
        mockMvc.perform(delete("/api/v1/pacientes/" + idLucia))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/api/v1/pacientes/" + idLucia))
                .andExpect(status().isNotFound());

        // Registrar cita a Juan y verificar que DELETE se bloquee
        LocalDate proximoLunes = LocalDate.now().with(TemporalAdjusters.next(DayOfWeek.MONDAY));
        String citaPayload = """
                {
                  "dniPaciente": "71234567",
                  "idHorario": %d,
                  "fechaCita": "%s",
                  "horaInicio": "09:30:00"
                }
                """.formatted(horarioLunes.getIdHorario(), proximoLunes);
        mockMvc.perform(post("/api/v1/citas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(citaPayload))
                .andExpect(status().isCreated());

        Long idJuan = pacienteRepository.findByDni("71234567").orElseThrow().getIdPersona();
        mockMvc.perform(delete("/api/v1/pacientes/" + idJuan))
                .andExpect(status().isBadRequest());
    }

    @Test
    void reprogramarCitaActualizaHorarioRecalculaDeudaYRespetaCrucesYPago() throws Exception {
        LocalDate proximoLunes = LocalDate.now().with(TemporalAdjusters.next(DayOfWeek.MONDAY));

        String citaJuan = """
                {
                  "dniPaciente": "71234567",
                  "idHorario": %d,
                  "idSede": %d,
                  "fechaCita": "%s",
                  "horaInicio": "09:30:00",
                  "prioridad": "NORMAL"
                }
                """.formatted(horarioLunes.getIdHorario(), sedeCentro.getIdSede(), proximoLunes);
        mockMvc.perform(post("/api/v1/citas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(citaJuan))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.deuda.montoTotal").value(150.00));

        Long codigoCitaJuan = citaRepository.findAll().getFirst().getCodigoCita();
        Long idDeudaJuan = deudaRepository.findAll().getFirst().getIdDeuda();

        // Otra paciente ocupa las 11:00:00
        String citaMaria = """
                {
                  "dniPaciente": "07451234",
                  "idHorario": %d,
                  "fechaCita": "%s",
                  "horaInicio": "11:00:00"
                }
                """.formatted(horarioLunes.getIdHorario(), proximoLunes);
        mockMvc.perform(post("/api/v1/citas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(citaMaria))
                .andExpect(status().isCreated());

        // Intentar reprogramar a la hora ocupada por Maria -> 409 Conflict
        String reprogramarCruce = """
                {
                  "idHorario": %d,
                  "fechaCita": "%s",
                  "horaInicio": "11:00:00"
                }
                """.formatted(horarioLunes.getIdHorario(), proximoLunes);
        mockMvc.perform(put("/api/v1/citas/" + codigoCitaJuan)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(reprogramarCruce))
                .andExpect(status().isConflict());

        // Reprogramar exitosamente a 10:30:00 con prioridad PREFERENTE
        String reprogramarValido = """
                {
                  "idHorario": %d,
                  "idSede": %d,
                  "fechaCita": "%s",
                  "horaInicio": "10:30:00",
                  "motivoServicio": "Cambio de horario por paciente",
                  "prioridad": "PREFERENTE"
                }
                """.formatted(horarioLunes.getIdHorario(), sedeCentro.getIdSede(), proximoLunes);
        mockMvc.perform(put("/api/v1/citas/" + codigoCitaJuan)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(reprogramarValido))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.cita.horaInicio").value("10:30:00"))
                .andExpect(jsonPath("$.cita.prioridad").value("PREFERENTE"))
                .andExpect(jsonPath("$.deuda.subtotal").value(146.19))
                .andExpect(jsonPath("$.deuda.igv").value(26.31))
                .andExpect(jsonPath("$.deuda.montoTotal").value(172.50));

        // 09:30:00 quedo libre en CUS 2.3 y 10:30:00 ahora esta ocupado
        mockMvc.perform(get("/api/v1/horarios/disponibles")
                        .param("fecha", proximoLunes.toString()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].horasOcupadas", not(hasItem("09:30:00"))))
                .andExpect(jsonPath("$[0].horasOcupadas", hasItem("10:30:00")));

        // Pagar deuda y verificar que ya no se puede reprogramar una cita PAGADA
        String pago = """
                {
                  "idDeuda": %d,
                  "montoRecibido": 172.50,
                  "metodoPago": "YAPE_PLIN",
                  "tipoComprobante": "BOLETA"
                }
                """.formatted(idDeudaJuan);
        mockMvc.perform(post("/api/v1/pagos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(pago))
                .andExpect(status().isCreated());

        mockMvc.perform(put("/api/v1/citas/" + codigoCitaJuan)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(reprogramarValido))
                .andExpect(status().isBadRequest());
    }

    @Test
    void cancelarCitaAnulaDeudaLiberaHorarioYBloquearPagoYDerivacion() throws Exception {
        LocalDate proximoLunes = LocalDate.now().with(TemporalAdjusters.next(DayOfWeek.MONDAY));

        String citaPayload = """
                {
                  "dniPaciente": "71234567",
                  "idHorario": %d,
                  "fechaCita": "%s",
                  "horaInicio": "09:30:00"
                }
                """.formatted(horarioLunes.getIdHorario(), proximoLunes);
        mockMvc.perform(post("/api/v1/citas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(citaPayload))
                .andExpect(status().isCreated());

        Long codigoCita = citaRepository.findAll().getFirst().getCodigoCita();
        Long idDeuda = deudaRepository.findAll().getFirst().getIdDeuda();

        // Cancelar con PATCH /cancelar
        mockMvc.perform(patch("/api/v1/citas/" + codigoCita + "/cancelar"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.cita.estadoActual").value("CANCELADA"))
                .andExpect(jsonPath("$.deuda.estadoActual").value("ANULADO"));

        // No debe aparecer como deuda pendiente en CUS 4.1
        mockMvc.perform(get("/api/v1/pagos/deudas/pendientes/71234567"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.cantidadPendientes").value(0));

        // Rechazar pago de deuda anulada (CUS 4.0) y derivacion de cita cancelada (CUS 5.0)
        String pagoAnulada = """
                {
                  "idDeuda": %d,
                  "montoRecibido": 150.00,
                  "metodoPago": "EFECTIVO",
                  "tipoComprobante": "BOLETA"
                }
                """.formatted(idDeuda);
        mockMvc.perform(post("/api/v1/pagos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(pagoAnulada))
                .andExpect(status().isBadRequest());

        mockMvc.perform(patch("/api/v1/citas/" + codigoCita + "/derivar"))
                .andExpect(status().isBadRequest());

        // Otro paciente puede reservar inmediatamente el mismo bloque horario liberado
        String citaMaria = """
                {
                  "dniPaciente": "07451234",
                  "idHorario": %d,
                  "fechaCita": "%s",
                  "horaInicio": "09:30:00"
                }
                """.formatted(horarioLunes.getIdHorario(), proximoLunes);
        mockMvc.perform(post("/api/v1/citas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(citaMaria))
                .andExpect(status().isCreated());

        Long codigoCitaMaria = citaRepository.findAll().stream()
                .filter(c -> !c.getCodigoCita().equals(codigoCita))
                .findFirst().orElseThrow().getCodigoCita();

        // Cancelar con DELETE /api/v1/citas/{codigoCita}
        mockMvc.perform(delete("/api/v1/citas/" + codigoCitaMaria))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.cita.estadoActual").value("CANCELADA"))
                .andExpect(jsonPath("$.deuda.estadoActual").value("ANULADO"));

        assertEquals(2, citaRepository.count());

        // OpenAPI expone todos los nuevos endpoints
        mockMvc.perform(get("/v3/api-docs"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.paths['/api/v1/pacientes']").exists())
                .andExpect(jsonPath("$.paths['/api/v1/pacientes/{idPaciente}']").exists())
                .andExpect(jsonPath("$.paths['/api/v1/citas/{codigoCita}'].put").exists())
                .andExpect(jsonPath("$.paths['/api/v1/citas/{codigoCita}'].delete").exists())
                .andExpect(jsonPath("$.paths['/api/v1/citas/{codigoCita}/cancelar'].patch").exists());
    }
}
