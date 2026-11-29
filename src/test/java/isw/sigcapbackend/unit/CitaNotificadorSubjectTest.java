package isw.sigcapbackend.unit;

import isw.sigcapbackend.model.Cita;
import isw.sigcapbackend.model.Consultorio;
import isw.sigcapbackend.model.Deuda;
import isw.sigcapbackend.model.HorarioMedico;
import isw.sigcapbackend.model.Medico;
import isw.sigcapbackend.model.Paciente;
import isw.sigcapbackend.model.Sede;
import isw.sigcapbackend.model.enums.EstadoCita;
import isw.sigcapbackend.model.enums.EstadoDeuda;
import isw.sigcapbackend.observer.CitaNotificadorSubject;
import isw.sigcapbackend.observer.CitaObservador;
import isw.sigcapbackend.observer.NotificacionCitaObservador;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.assertEquals;

class CitaNotificadorSubjectTest {

    @Test
    void subjectNotificaYDesuscribeObservadoresCorrectamente() {
        NotificacionCitaObservador notificacionObserver = new NotificacionCitaObservador();
        AtomicInteger contadorCustom = new AtomicInteger(0);
        CitaObservador customObserver = (cita, deuda) -> contadorCustom.incrementAndGet();

        CitaNotificadorSubject subject = new CitaNotificadorSubject(List.of(notificacionObserver));
        subject.agregarObservador(customObserver);

        Sede sede = Sede.builder().nombre("Sede Lima Centro").build();
        Consultorio consultorio = Consultorio.builder().sede(sede).numero(3).piso(2).build();
        HorarioMedico horario = HorarioMedico.builder().consultorio(consultorio).build();
        Paciente paciente = Paciente.builder().dni("71234567").nombres("Juan").apellidos("Perez").build();
        Medico medico = Medico.builder().nombres("Adriel").apellidos("Mendoza").build();
        Cita cita = Cita.builder()
                .codigoCita(1L)
                .paciente(paciente)
                .medico(medico)
                .horarioMedico(horario)
                .fechaCita(LocalDate.of(2026, 11, 23))
                .horaInicio(LocalTime.of(9, 0))
                .estadoActual(EstadoCita.EN_ESPERA_DE_PAGO)
                .build();
        Deuda deuda = Deuda.builder()
                .idDeuda(1L)
                .cita(cita)
                .montoTotal(new BigDecimal("150.00"))
                .estadoActual(EstadoDeuda.POR_CANCELAR)
                .build();

        subject.notificarObservadores(cita, deuda);
        assertEquals(1, notificacionObserver.getHistorialNotificaciones().size());
        assertEquals(1, contadorCustom.get());

        subject.eliminarObservador(customObserver);
        subject.notificarObservadores(cita, deuda);
        assertEquals(2, notificacionObserver.getHistorialNotificaciones().size());
        assertEquals(1, contadorCustom.get());
    }
}
