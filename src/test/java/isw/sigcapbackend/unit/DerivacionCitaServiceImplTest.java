package isw.sigcapbackend.unit;

import isw.sigcapbackend.dto.response.DerivacionCitaResponseDTO;
import isw.sigcapbackend.exception.RecursoNoEncontradoException;
import isw.sigcapbackend.exception.ReglaNegocioException;
import isw.sigcapbackend.model.Cita;
import isw.sigcapbackend.model.Consultorio;
import isw.sigcapbackend.model.Deuda;
import isw.sigcapbackend.model.Especialidad;
import isw.sigcapbackend.model.HorarioMedico;
import isw.sigcapbackend.model.Medico;
import isw.sigcapbackend.model.Paciente;
import isw.sigcapbackend.model.Sede;
import isw.sigcapbackend.model.enums.EstadoCita;
import isw.sigcapbackend.model.enums.EstadoDeuda;
import isw.sigcapbackend.model.enums.TipoPersona;
import isw.sigcapbackend.repository.CitaRepository;
import isw.sigcapbackend.repository.DeudaRepository;
import isw.sigcapbackend.service.impl.DerivacionCitaServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class DerivacionCitaServiceImplTest {

    @Mock
    private CitaRepository citaRepository;
    @Mock
    private DeudaRepository deudaRepository;

    private DerivacionCitaServiceImpl service;

    @BeforeEach
    void setUp() {
        service = new DerivacionCitaServiceImpl(citaRepository, deudaRepository);
    }

    @Test
    void derivarCitaExitosaCuandoDeudaEstaCancelada() {
        Cita cita = crearCita(1L, EstadoCita.PAGADA);
        Deuda deuda = crearDeuda(10L, cita, EstadoDeuda.CANCELADO);

        when(citaRepository.findByCodigoCitaConDetalles(1L)).thenReturn(Optional.of(cita));
        when(deudaRepository.findByCitaCodigoCita(1L)).thenReturn(Optional.of(deuda));

        DerivacionCitaResponseDTO response = service.derivarCitaAConsultorio(1L);

        assertEquals(EstadoCita.EN_SALA, response.getEstadoCita());
        assertEquals(EstadoDeuda.CANCELADO, response.getEstadoDeuda());
        assertEquals("Consultorio 3 - Piso 2", response.getUbicacionConsultorio());
        assertEquals(EstadoCita.EN_SALA, cita.getEstadoActual());
        verify(citaRepository).save(cita);
    }

    @Test
    void derivarCitaRechazaEstadosInvalidosYDeudaNoCancelada() {
        when(citaRepository.findByCodigoCitaConDetalles(999L)).thenReturn(Optional.empty());
        assertThrows(RecursoNoEncontradoException.class, () -> service.derivarCitaAConsultorio(999L));

        when(citaRepository.findByCodigoCitaConDetalles(2L))
                .thenReturn(Optional.of(crearCita(2L, EstadoCita.CANCELADA)));
        assertThrows(ReglaNegocioException.class, () -> service.derivarCitaAConsultorio(2L));

        when(citaRepository.findByCodigoCitaConDetalles(3L))
                .thenReturn(Optional.of(crearCita(3L, EstadoCita.EN_SALA)));
        assertThrows(ReglaNegocioException.class, () -> service.derivarCitaAConsultorio(3L));

        when(citaRepository.findByCodigoCitaConDetalles(4L))
                .thenReturn(Optional.of(crearCita(4L, EstadoCita.ATENDIDA)));
        assertThrows(ReglaNegocioException.class, () -> service.derivarCitaAConsultorio(4L));

        Cita citaSinDeuda = crearCita(5L, EstadoCita.EN_ESPERA_DE_PAGO);
        when(citaRepository.findByCodigoCitaConDetalles(5L)).thenReturn(Optional.of(citaSinDeuda));
        when(deudaRepository.findByCitaCodigoCita(5L)).thenReturn(Optional.empty());
        assertThrows(RecursoNoEncontradoException.class, () -> service.derivarCitaAConsultorio(5L));

        Cita citaPendiente = crearCita(6L, EstadoCita.EN_ESPERA_DE_PAGO);
        Deuda deudaPendiente = crearDeuda(60L, citaPendiente, EstadoDeuda.POR_CANCELAR);
        when(citaRepository.findByCodigoCitaConDetalles(6L)).thenReturn(Optional.of(citaPendiente));
        when(deudaRepository.findByCitaCodigoCita(6L)).thenReturn(Optional.of(deudaPendiente));
        assertThrows(ReglaNegocioException.class, () -> service.derivarCitaAConsultorio(6L));
    }

    private Cita crearCita(Long codigoCita, EstadoCita estado) {
        Sede sede = Sede.builder().idSede(1L).nombre("Sede Lima Centro").build();
        Consultorio consultorio = Consultorio.builder().idConsultorio(1L).sede(sede).numero(3).piso(2).build();
        Especialidad especialidad = Especialidad.builder()
                .idEspecialidad(1L)
                .nombre("Ansiedad y Estres")
                .tarifaBase(new BigDecimal("127.12"))
                .build();
        Medico medico = Medico.builder()
                .idPersona(2L)
                .nombres("Adriel")
                .apellidos("Mendoza")
                .tipo(TipoPersona.MEDICO)
                .especialidad(especialidad)
                .build();
        Paciente paciente = Paciente.builder()
                .idPersona(3L)
                .dni("71234567")
                .nombres("Juan")
                .apellidos("Perez")
                .tipo(TipoPersona.PACIENTE)
                .build();
        HorarioMedico horario = HorarioMedico.builder().idHorario(1L).medico(medico).consultorio(consultorio).build();
        return Cita.builder()
                .codigoCita(codigoCita)
                .paciente(paciente)
                .medico(medico)
                .horarioMedico(horario)
                .estadoActual(estado)
                .build();
    }

    private Deuda crearDeuda(Long idDeuda, Cita cita, EstadoDeuda estado) {
        return Deuda.builder()
                .idDeuda(idDeuda)
                .cita(cita)
                .estadoActual(estado)
                .montoTotal(new BigDecimal("150.00"))
                .build();
    }
}
