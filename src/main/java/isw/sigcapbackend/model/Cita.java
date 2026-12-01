package isw.sigcapbackend.model;

import isw.sigcapbackend.model.enums.EstadoCita;
import isw.sigcapbackend.model.enums.EstadoDeuda;
import isw.sigcapbackend.model.enums.TipoTarifa;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;

/**
 * Entidad Cita.
 * Aplica los patrones GRASP Experto (verificacion de cruces y ubicacion de consultorio)
 * y Creador (construccion de su Deuda asociada en CUS 2.2).
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "cita")
public class Cita {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "codigo_cita")
    private Long codigoCita;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_paciente", nullable = false)
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    private Paciente paciente;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_medico", nullable = false)
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    private Medico medico;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_horario", nullable = false)
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    private HorarioMedico horarioMedico;

    @Column(name = "fecha_cita", nullable = false)
    private LocalDate fechaCita;

    @Column(name = "hora_inicio", nullable = false)
    private LocalTime horaInicio;

    @Column(name = "motivo_servicio", length = 200)
    private String motivoServicio;

    @Enumerated(EnumType.STRING)
    @Column(name = "prioridad", nullable = false, length = 20)
    private TipoTarifa prioridad;

    @Enumerated(EnumType.STRING)
    @Column(name = "estado_actual", nullable = false, length = 30)
    private EstadoCita estadoActual;

    public boolean estaActiva() {
        return estadoActual != EstadoCita.CANCELADA;
    }

    public boolean puedeModificarseOCancelarse() {
        return this.estadoActual == EstadoCita.EN_ESPERA_DE_PAGO;
    }

    public boolean verificarCruce(LocalDate fecha, LocalTime hora) {
        if (!estaActiva() || fecha == null || hora == null) {
            return false;
        }
        return fecha.equals(fechaCita) && hora.equals(horaInicio);
    }

    public String obtenerUbicacionConsultorio() {
        if (horarioMedico == null || horarioMedico.getConsultorio() == null) {
            return "Consultorio por asignar";
        }
        return horarioMedico.getConsultorio().obtenerEtiquetaUbicacion();
    }

    /**
     * Patron GRASP Creador: Cita registra la informacion financiera vinculada
     * e instancia la Deuda correspondiente en estado inicial POR_CANCELAR.
     */
    public Deuda crearDeuda(String concepto, BigDecimal subtotal, BigDecimal igv, BigDecimal montoTotal) {
        return Deuda.builder()
                .cita(this)
                .concepto(concepto)
                .subtotal(subtotal)
                .igv(igv)
                .montoTotal(montoTotal)
                .estadoActual(EstadoDeuda.POR_CANCELAR)
                .build();
    }
    public void marcarPagada() {
        this.estadoActual = EstadoCita.PAGADA;
    }

    public void marcarEnSala() {
        this.estadoActual = EstadoCita.EN_SALA;
    }

    public void marcarCancelada() {
        this.estadoActual = EstadoCita.CANCELADA;
    }
}
