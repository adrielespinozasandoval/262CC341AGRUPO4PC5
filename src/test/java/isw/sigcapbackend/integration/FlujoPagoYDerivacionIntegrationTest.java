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

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@ActiveProfiles("test")
class FlujoPagoYDerivacionIntegrationTest {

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
    void flujoCompletoCitaBloqueoDerivacionPagoBoletaYDerivacionExitosa() throws Exception {
        LocalDate proximoLunes = LocalDate.now().with(TemporalAdjusters.next(DayOfWeek.MONDAY));

        // 1. CUS 2.1: Registrar cita y generar deuda de S/ 150.00
        String citaPayload = """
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
                        .content(citaPayload))
                .andExpect(status().isCreated());

        Long codigoCita = citaRepository.findAll().getFirst().getCodigoCita();
        Long idDeuda = deudaRepository.findAll().getFirst().getIdDeuda();

        // 2. CUS 5.0 (Restriccion #8): Debe bloquear derivacion si la deuda no esta pagada
        mockMvc.perform(patch("/api/v1/citas/" + codigoCita + "/derivar"))
                .andExpect(status().isBadRequest());

        // 3. CUS 4.1: Buscar deudas pendientes por DNI
        mockMvc.perform(get("/api/v1/pagos/deudas/pendientes/71234567"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.cantidadPendientes").value(1))
                .andExpect(jsonPath("$.totalPendiente").value(150.00));

        // 4. CUS 4.0: Rechazar monto insuficiente
        String pagoInsuficiente = """
                {
                  "idDeuda": %d,
                  "montoRecibido": 100.00,
                  "metodoPago": "EFECTIVO",
                  "tipoComprobante": "BOLETA"
                }
                """.formatted(idDeuda);

        mockMvc.perform(post("/api/v1/pagos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(pagoInsuficiente))
                .andExpect(status().isBadRequest());

        // 5. CUS 4.0: Procesar pago exitoso con Boleta (vuelto S/ 50.00)
        String pagoExitoso = """
                {
                  "idDeuda": %d,
                  "montoRecibido": 200.00,
                  "metodoPago": "EFECTIVO",
                  "tipoComprobante": "BOLETA"
                }
                """.formatted(idDeuda);

        mockMvc.perform(post("/api/v1/pagos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(pagoExitoso))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.tipo").value("BOLETA"))
                .andExpect(jsonPath("$.documentoCliente").value("71234567"))
                .andExpect(jsonPath("$.totalPagado").value(150.00))
                .andExpect(jsonPath("$.vuelto").value(50.00))
                .andExpect(jsonPath("$.estadoDeuda").value("CANCELADO"))
                .andExpect(jsonPath("$.estadoCita").value("PAGADA"));

        assertEquals(1, comprobanteRepository.count());
        Long numComprobante = comprobanteRepository.findAll().getFirst().getNumComprobante();

        // Consultas de comprobantes emitidos (CUS 4.0) y bandeja de enfermeria (CUS 5.0)
        mockMvc.perform(get("/api/v1/pagos/comprobantes"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1));

        mockMvc.perform(get("/api/v1/pagos/comprobantes/" + numComprobante))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.tipo").value("BOLETA"));

        mockMvc.perform(get("/api/v1/pagos/comprobantes/paciente/71234567"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1));

        mockMvc.perform(get("/api/v1/citas/pendientes-derivacion"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].codigoCita").value(codigoCita));

        // 6. CUS 4.0: Rechazar doble pago
        mockMvc.perform(post("/api/v1/pagos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(pagoExitoso))
                .andExpect(status().isBadRequest());

        // 7. CUS 5.0: Derivar cita a consultorio ahora que la deuda esta cancelada
        mockMvc.perform(patch("/api/v1/citas/" + codigoCita + "/derivar"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.estadoCita").value("EN_SALA"))
                .andExpect(jsonPath("$.ubicacionConsultorio").value("Consultorio 3 - Piso 2"));

        // 8. CUS 5.0: Ya derivada no debe figurar en pendientes ni permitir doble derivacion
        mockMvc.perform(get("/api/v1/citas/pendientes-derivacion"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(0));

        mockMvc.perform(patch("/api/v1/citas/" + codigoCita + "/derivar"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void rechazaRucInvalidoYRecursosInexistentes() throws Exception {
        LocalDate proximoLunes = LocalDate.now().with(TemporalAdjusters.next(DayOfWeek.MONDAY));

        String citaPayload = """
                {
                  "dniPaciente": "71234567",
                  "idHorario": %d,
                  "fechaCita": "%s",
                  "horaInicio": "11:30:00",
                  "prioridad": "NORMAL"
                }
                """.formatted(horarioLunes.getIdHorario(), proximoLunes);

        mockMvc.perform(post("/api/v1/citas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(citaPayload))
                .andExpect(status().isCreated());

        Long idDeuda = deudaRepository.findAll().getFirst().getIdDeuda();

        String pagoRucInvalido = """
                {
                  "idDeuda": %d,
                  "montoRecibido": 150.00,
                  "metodoPago": "TARJETA",
                  "tipoComprobante": "FACTURA",
                  "documentoCliente": "123"
                }
                """.formatted(idDeuda);

        mockMvc.perform(post("/api/v1/pagos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(pagoRucInvalido))
                .andExpect(status().isBadRequest());

        mockMvc.perform(get("/api/v1/pagos/comprobantes/999999"))
                .andExpect(status().isNotFound());

        mockMvc.perform(get("/api/v1/deudas/999999"))
                .andExpect(status().isNotFound());

        mockMvc.perform(patch("/api/v1/citas/999999/derivar"))
                .andExpect(status().isNotFound());
    }

    @Test
    void procesarPagoConFacturaYVerificarSwaggerOpenApi() throws Exception {
        LocalDate proximoLunes = LocalDate.now().with(TemporalAdjusters.next(DayOfWeek.MONDAY));

        String citaPayload = """
                {
                  "dniPaciente": "71234567",
                  "idHorario": %d,
                  "fechaCita": "%s",
                  "horaInicio": "10:30:00",
                  "prioridad": "NORMAL"
                }
                """.formatted(horarioLunes.getIdHorario(), proximoLunes);

        mockMvc.perform(post("/api/v1/citas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(citaPayload))
                .andExpect(status().isCreated());

        Long idDeuda = deudaRepository.findAll().getFirst().getIdDeuda();

        String pagoFactura = """
                {
                  "idDeuda": %d,
                  "montoRecibido": 150.00,
                  "metodoPago": "TARJETA",
                  "tipoComprobante": "FACTURA",
                  "documentoCliente": "20123456789"
                }
                """.formatted(idDeuda);

        mockMvc.perform(post("/api/v1/pagos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(pagoFactura))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.tipo").value("FACTURA"))
                .andExpect(jsonPath("$.documentoCliente").value("20123456789"));

        mockMvc.perform(get("/v3/api-docs"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.paths['/api/v1/pagos']").exists())
                .andExpect(jsonPath("$.paths['/api/v1/citas/{codigoCita}/derivar']").exists());
    }
}
