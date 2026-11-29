package isw.sigcapbackend.model;

import isw.sigcapbackend.model.enums.DiaSemana;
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

import java.time.LocalDate;
import java.time.LocalTime;

/**
 * Entidad HorarioMedico.
 * Aplica el patron GRASP Experto en Informacion para evaluar su disponibilidad
 * segun dia de la semana, rango horario y estado activo.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "horario_medico")
public class HorarioMedico {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_horario")
    private Long idHorario;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_medico", nullable = false)
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    private Medico medico;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_consultorio", nullable = false)
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    private Consultorio consultorio;

    @Enumerated(EnumType.STRING)
    @Column(name = "dia", nullable = false, length = 15)
    private DiaSemana dia;

    @Column(name = "hora_inicio", nullable = false)
    private LocalTime horaInicio;

    @Column(name = "hora_fin", nullable = false)
    private LocalTime horaFin;

    @Column(name = "disponible", nullable = false)
    private Boolean disponible;

    public boolean correspondeADia(LocalDate fecha) {
        if (fecha == null || dia == null) {
            return false;
        }
        return dia == DiaSemana.fromLocalDate(fecha);
    }

    public boolean contieneHora(LocalTime hora) {
        if (hora == null || horaInicio == null || horaFin == null) {
            return false;
        }
        return !hora.isBefore(horaInicio) && hora.isBefore(horaFin);
    }

    public boolean estaDisponiblePara(LocalDate fecha, LocalTime hora) {
        return Boolean.TRUE.equals(disponible) && correspondeADia(fecha) && contieneHora(hora);
    }
}
