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

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@ActiveProfiles("test")
class RegistrarCitaIntegrationTest {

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
    private Sede sedeNorte;
    private Especialidad especialidadAnsiedad;
    private Medico medicoAdriel;
    private Paciente pacienteJuan;
    private Paciente pacienteMaria;
    private HorarioMedico horarioLunes;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.webAppContextSetup(webApplicationContext).build();

        comprobanteRepository.deleteAll();
        deudaRepository.deleteAll();
        citaRepository.deleteAll();
        horarioMedicoRepository.deleteAll();
        consultorioRepository.deleteAll();
        sedeRepository.deleteAll();
        medicoRepository.deleteAll();
        pacienteRepository.deleteAll();
        especialidadRepository.deleteAll();

        sedeCentro = sedeRepository.save(Sede.builder()
                .nombre("Sede Lima Centro")
                .direccion("Av. Garcilaso 1240")
                .telefono("01-3304500")
                .build());
        sedeNorte = sedeRepository.save(Sede.builder()
                .nombre("Sede San Miguel")
                .direccion("Av. La Marina 2150")
                .telefono("01-4527800")
                .build());

        Consultorio consultorioCentro = consultorioRepository.save(Consultorio.builder()
                .sede(sedeCentro)
                .numero(3)
                .piso(2)
                .build());

        especialidadAnsiedad = especialidadRepository.save(Especialidad.builder()
                .nombre("Ansiedad y Estres")
                .descripcion("Terapia cognitivo-conductual")
                .tarifaBase(new BigDecimal("127.12"))
                .build());

        medicoAdriel = medicoRepository.save(Medico.builder()
                .dni("40123456")
                .nombres("Adriel")
                .apellidos("Mendoza")
                .telefono("987654321")
                .tipo(TipoPersona.MEDICO)
                .especialidad(especialidadAnsiedad)
                .build());

        pacienteJuan = pacienteRepository.save(Paciente.builder()
                .dni("71234567")
                .nombres("Juan")
                .apellidos("Perez")
                .telefono("999000111")
                .tipo(TipoPersona.PACIENTE)
                .build());

        pacienteMaria = pacienteRepository.save(Paciente.builder()
                .dni("07451234")
                .nombres("Maria")
                .apellidos("Gonzalez")
                .telefono("999222333")
                .tipo(TipoPersona.PACIENTE)
                .build());

        horarioLunes = horarioMedicoRepository.save(HorarioMedico.builder()
                .medico(medicoAdriel)
                .consultorio(consultorioCentro)
                .dia(DiaSemana.LUNES)
                .horaInicio(LocalTime.of(9, 0))
                .horaFin(LocalTime.of(13, 0))
                .disponible(true)
                .build());
    }

    @Test
    void consultarCatalogosYHorariosDisponiblesCUS23() throws Exception {
        LocalDate proximoLunes = LocalDate.now().with(TemporalAdjusters.next(DayOfWeek.MONDAY));

        mockMvc.perform(get("/api/v1/catalogos/sedes"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2));

        mockMvc.perform(get("/api/v1/catalogos/especialidades"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].nombre").value("Ansiedad y Estres"));

        mockMvc.perform(get("/api/v1/catalogos/medicos")
                        .param("idEspecialidad", especialidadAnsiedad.getIdEspecialidad().toString()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].nombreCompleto").value("Adriel Mendoza"));

        mockMvc.perform(get("/api/v1/catalogos/pacientes/dni/07451234"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nombreCompleto").value("Maria Gonzalez"));

        mockMvc.perform(get("/api/v1/horarios/disponibles")
                        .param("idEspecialidad", especialidadAnsiedad.getIdEspecialidad().toString())
                        .param("idSede", sedeCentro.getIdSede().toString())
                        .param("fecha", proximoLunes.toString()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].ubicacionConsultorio").value("Consultorio 3 - Piso 2"));

        mockMvc.perform(get("/api/v1/horarios/" + horarioLunes.getIdHorario() + "/disponibilidad")
                        .param("fecha", proximoLunes.toString())
                        .param("horaInicio", "09:30"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.disponible").value(true));
    }

    @Test
    void registrarCitaMedicaExitosaCUS21GeneraDeudaCUS22YPermiteConsultar() throws Exception {
        LocalDate proximoLunes = LocalDate.now().with(TemporalAdjusters.next(DayOfWeek.MONDAY));
        String payload = """
                {
                  "dniPaciente": "71234567",
                  "idHorario": %d,
                  "idSede": %d,
                  "fechaCita": "%s",
                  "horaInicio": "09:30:00",
                  "motivoServicio": "Primera consulta psicologica",
                  "prioridad": "NORMAL"
                }
                """.formatted(horarioLunes.getIdHorario(), sedeCentro.getIdSede(), proximoLunes);

        mockMvc.perform(post("/api/v1/citas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(payload))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.cita.estadoActual").value("EN_ESPERA_DE_PAGO"))
                .andExpect(jsonPath("$.cita.ubicacionConsultorio").value("Consultorio 3 - Piso 2"))
                .andExpect(jsonPath("$.cita.nombreSede").value("Sede Lima Centro"))
                .andExpect(jsonPath("$.deuda.estadoActual").value("POR_CANCELAR"))
                .andExpect(jsonPath("$.deuda.subtotal").value(127.12))
                .andExpect(jsonPath("$.deuda.igv").value(22.88))
                .andExpect(jsonPath("$.deuda.montoTotal").value(150.00));

        assertEquals(1, citaRepository.count());
        assertEquals(1, deudaRepository.count());

        Long codigoCita = citaRepository.findAll().getFirst().getCodigoCita();
        Long idDeuda = deudaRepository.findAll().getFirst().getIdDeuda();

        mockMvc.perform(get("/api/v1/citas/" + codigoCita))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.dniPaciente").value("71234567"));

        mockMvc.perform(get("/api/v1/deudas/" + idDeuda))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.montoTotal").value(150.00));

        mockMvc.perform(get("/api/v1/deudas/cita/" + codigoCita))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.montoTotal").value(150.00));

        mockMvc.perform(get("/api/v1/horarios/disponibles")
                        .param("fecha", proximoLunes.toString()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].horasOcupadas[0]").value("09:30:00"));
    }

    @Test
    void registrarCitaConTarifasPreferenteYConvenioAplicaEstrategiaPolimorfica() throws Exception {
        LocalDate lunes1 = LocalDate.now().with(TemporalAdjusters.next(DayOfWeek.MONDAY));
        LocalDate lunes2 = lunes1.plusWeeks(1);

        String payloadPreferente = """
                {
                  "idPaciente": %d,
                  "idHorario": %d,
                  "fechaCita": "%s",
                  "horaInicio": "10:00:00",
                  "prioridad": "PREFERENTE"
                }
                """.formatted(pacienteJuan.getIdPersona(), horarioLunes.getIdHorario(), lunes1);

        mockMvc.perform(post("/api/v1/citas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(payloadPreferente))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.deuda.subtotal").value(146.19))
                .andExpect(jsonPath("$.deuda.igv").value(26.31))
                .andExpect(jsonPath("$.deuda.montoTotal").value(172.50));

        String payloadConvenio = """
                {
                  "idPaciente": %d,
                  "idHorario": %d,
                  "fechaCita": "%s",
                  "horaInicio": "11:00:00",
                  "prioridad": "CONVENIO"
                }
                """.formatted(pacienteMaria.getIdPersona(), horarioLunes.getIdHorario(), lunes2);

        mockMvc.perform(post("/api/v1/citas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(payloadConvenio))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.deuda.subtotal").value(101.70))
                .andExpect(jsonPath("$.deuda.igv").value(18.31))
                .andExpect(jsonPath("$.deuda.montoTotal").value(120.01));
    }

    @Test
    void rechazaCruceHorarioSinCrearDeudaHuerfana() throws Exception {
        LocalDate proximoLunes = LocalDate.now().with(TemporalAdjusters.next(DayOfWeek.MONDAY));

        String primeraReserva = """
                {
                  "dniPaciente": "71234567",
                  "idHorario": %d,
                  "fechaCita": "%s",
                  "horaInicio": "09:30:00"
                }
                """.formatted(horarioLunes.getIdHorario(), proximoLunes);

        mockMvc.perform(post("/api/v1/citas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(primeraReserva))
                .andExpect(status().isCreated());

        String segundaReservaMismaHora = """
                {
                  "dniPaciente": "07451234",
                  "idHorario": %d,
                  "fechaCita": "%s",
                  "horaInicio": "09:30:00"
                }
                """.formatted(horarioLunes.getIdHorario(), proximoLunes);

        mockMvc.perform(post("/api/v1/citas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(segundaReservaMismaHora))
                .andExpect(status().isConflict());

        assertEquals(1, citaRepository.count());
        assertEquals(1, deudaRepository.count());
    }

    @Test
    void rechazaDiaIncompatibleSedeIncorrectaYDniInexistente() throws Exception {
        LocalDate proximoMartes = LocalDate.now().with(TemporalAdjusters.next(DayOfWeek.TUESDAY));
        LocalDate proximoLunes = LocalDate.now().with(TemporalAdjusters.next(DayOfWeek.MONDAY));

        String payloadDiaIncompatible = """
                {
                  "dniPaciente": "71234567",
                  "idHorario": %d,
                  "fechaCita": "%s",
                  "horaInicio": "09:30:00"
                }
                """.formatted(horarioLunes.getIdHorario(), proximoMartes);

        mockMvc.perform(post("/api/v1/citas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(payloadDiaIncompatible))
                .andExpect(status().isConflict());

        String payloadSedeIncorrecta = """
                {
                  "dniPaciente": "71234567",
                  "idHorario": %d,
                  "idSede": %d,
                  "fechaCita": "%s",
                  "horaInicio": "09:30:00"
                }
                """.formatted(horarioLunes.getIdHorario(), sedeNorte.getIdSede(), proximoLunes);

        mockMvc.perform(post("/api/v1/citas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(payloadSedeIncorrecta))
                .andExpect(status().isBadRequest());

        String payloadDniInexistente = """
                {
                  "dniPaciente": "99999999",
                  "idHorario": %d,
                  "fechaCita": "%s",
                  "horaInicio": "09:30:00"
                }
                """.formatted(horarioLunes.getIdHorario(), proximoLunes);

        mockMvc.perform(post("/api/v1/citas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(payloadDniInexistente))
                .andExpect(status().isNotFound());
    }

    @Test
    void openApiV3DocsRespondeCorrectamente() throws Exception {
        mockMvc.perform(get("/v3/api-docs"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.openapi").exists())
                .andExpect(jsonPath("$.paths['/api/v1/citas']").exists());
    }
}
