package isw.sigcapbackend.unit;

import isw.sigcapbackend.model.Cita;
import isw.sigcapbackend.model.Consultorio;
import isw.sigcapbackend.model.Deuda;
import isw.sigcapbackend.model.Especialidad;
import isw.sigcapbackend.model.HorarioMedico;
import isw.sigcapbackend.model.Medico;
import isw.sigcapbackend.model.Paciente;
import isw.sigcapbackend.model.Persona;
import isw.sigcapbackend.model.Sede;
import isw.sigcapbackend.model.enums.DiaSemana;
import isw.sigcapbackend.model.enums.EstadoCita;
import isw.sigcapbackend.model.enums.EstadoDeuda;
import isw.sigcapbackend.model.enums.TipoPersona;
import isw.sigcapbackend.model.enums.TipoTarifa;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.temporal.TemporalAdjusters;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class DomainExpertTest {

    @Test
    void lspPersonaPermiteSustituirPacienteYMedico() {
        Persona paciente = Paciente.builder()
                .idPersona(1L)
                .dni("71234567")
                .nombres("Juan")
                .apellidos("Perez")
                .tipo(TipoPersona.PACIENTE)
                .build();

        Persona medico = Medico.builder()
                .idPersona(2L)
                .dni("40123456")
                .nombres("Adriel")
                .apellidos("Mendoza")
                .tipo(TipoPersona.MEDICO)
                .especialidad(Especialidad.builder()
                        .idEspecialidad(1L)
                        .nombre("Ansiedad")
                        .tarifaBase(new BigDecimal("127.12"))
                        .build())
                .build();

        assertEquals("Juan Perez", paciente.getNombreCompleto());
        assertEquals("Adriel Mendoza", medico.getNombreCompleto());
    }

    @Test
    void horarioMedicoExpertoValidaDisponibilidadPorDiaYHora() {
        LocalDate proximoLunes = LocalDate.now().with(TemporalAdjusters.next(DayOfWeek.MONDAY));
        LocalDate proximoMartes = proximoLunes.plusDays(1);

        HorarioMedico horario = HorarioMedico.builder()
                .idHorario(1L)
                .dia(DiaSemana.LUNES)
                .horaInicio(LocalTime.of(9, 0))
                .horaFin(LocalTime.of(13, 0))
                .disponible(true)
                .build();

        assertTrue(horario.estaDisponiblePara(proximoLunes, LocalTime.of(10, 0)));
        assertFalse(horario.estaDisponiblePara(proximoMartes, LocalTime.of(10, 0)));
        assertFalse(horario.estaDisponiblePara(proximoLunes, LocalTime.of(13, 0)));
        assertFalse(horario.estaDisponiblePara(proximoLunes, LocalTime.of(8, 30)));
    }

    @Test
    void citaExpertoYCreadorVerificanCruceUbicacionYCreanDeuda() {
        LocalDate proximoLunes = LocalDate.now().with(TemporalAdjusters.next(DayOfWeek.MONDAY));
        Sede sede = Sede.builder().idSede(1L).nombre("Sede Lima Centro").direccion("Av. Lima 123").build();
        Consultorio consultorio = Consultorio.builder().idConsultorio(1L).sede(sede).numero(3).piso(2).build();
        HorarioMedico horario = HorarioMedico.builder()
                .idHorario(1L)
                .consultorio(consultorio)
                .dia(DiaSemana.LUNES)
                .horaInicio(LocalTime.of(9, 0))
                .horaFin(LocalTime.of(13, 0))
                .disponible(true)
                .build();

        Cita cita = Cita.builder()
                .codigoCita(10L)
                .horarioMedico(horario)
                .fechaCita(proximoLunes)
                .horaInicio(LocalTime.of(9, 30))
                .prioridad(TipoTarifa.NORMAL)
                .estadoActual(EstadoCita.EN_ESPERA_DE_PAGO)
                .build();

        assertTrue(cita.verificarCruce(proximoLunes, LocalTime.of(9, 30)));
        assertFalse(cita.verificarCruce(proximoLunes, LocalTime.of(10, 0)));
        assertEquals("Consultorio 3 - Piso 2", cita.obtenerUbicacionConsultorio());

        Deuda deuda = cita.crearDeuda(
                "Consulta Psicologica - Cita #10",
                new BigDecimal("127.12"),
                new BigDecimal("22.88"),
                new BigDecimal("150.00"));
        assertEquals(EstadoDeuda.POR_CANCELAR, deuda.getEstadoActual());
        assertTrue(deuda.estaPendiente());
        assertEquals(cita, deuda.getCita());
    }

    @Test
    void citaYDeudaPermitenCancelarAnularYActualizarCalculoSinCruces() {
        LocalDate proximoLunes = LocalDate.now().with(TemporalAdjusters.next(DayOfWeek.MONDAY));
        Cita cita = Cita.builder()
                .codigoCita(20L)
                .fechaCita(proximoLunes)
                .horaInicio(LocalTime.of(10, 0))
                .prioridad(TipoTarifa.NORMAL)
                .estadoActual(EstadoCita.EN_ESPERA_DE_PAGO)
                .build();

        assertTrue(cita.puedeModificarseOCancelarse());
        assertTrue(cita.verificarCruce(proximoLunes, LocalTime.of(10, 0)));

        Deuda deuda = cita.crearDeuda(
                "Consulta Psicologica - Cita #20",
                new BigDecimal("127.12"),
                new BigDecimal("22.88"),
                new BigDecimal("150.00"));

        deuda.actualizarCalculo(
                "Consulta Psicologica (PREFERENTE) - Cita #20",
                new BigDecimal("146.19"),
                new BigDecimal("26.31"),
                new BigDecimal("172.50"));
        assertEquals(new BigDecimal("172.50"), deuda.getMontoTotal());

        cita.marcarCancelada();
        deuda.marcarAnulada();

        assertFalse(cita.estaActiva());
        assertFalse(cita.puedeModificarseOCancelarse());
        assertFalse(cita.verificarCruce(proximoLunes, LocalTime.of(10, 0)));
        assertEquals(EstadoCita.CANCELADA, cita.getEstadoActual());
        assertEquals(EstadoDeuda.ANULADO, deuda.getEstadoActual());
        assertFalse(deuda.estaPendiente());
        assertFalse(deuda.estaCancelada());
    }
}
