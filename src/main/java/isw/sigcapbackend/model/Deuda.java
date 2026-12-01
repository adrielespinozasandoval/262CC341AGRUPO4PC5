package isw.sigcapbackend.model;

import isw.sigcapbackend.model.enums.EstadoDeuda;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.math.BigDecimal;

/**
 * Entidad Deuda asociada a una Cita (CUS 2.2 Generar Deuda).
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "deuda")
public class Deuda {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_deuda")
    private Long idDeuda;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "codigo_cita", nullable = false, unique = true)
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    private Cita cita;

    @Column(name = "concepto", nullable = false, length = 200)
    private String concepto;

    @Column(name = "subtotal", nullable = false, precision = 10, scale = 2)
    private BigDecimal subtotal;

    @Column(name = "igv", nullable = false, precision = 10, scale = 2)
    private BigDecimal igv;

    @Column(name = "monto_total", nullable = false, precision = 10, scale = 2)
    private BigDecimal montoTotal;

    @Enumerated(EnumType.STRING)
    @Column(name = "estado_actual", nullable = false, length = 30)
    private EstadoDeuda estadoActual;

    public boolean estaPendiente() {
        return estadoActual == EstadoDeuda.POR_CANCELAR;
    }

    public boolean estaCancelada() {
        return estadoActual == EstadoDeuda.CANCELADO;
    }

    public void marcarCancelado() {
        this.estadoActual = EstadoDeuda.CANCELADO;
    }

    public void marcarAnulada() {
        this.estadoActual = EstadoDeuda.ANULADO;
    }

    public void actualizarCalculo(String concepto, BigDecimal subtotal, BigDecimal igv, BigDecimal montoTotal) {
        this.concepto = concepto;
        this.subtotal = subtotal;
        this.igv = igv;
        this.montoTotal = montoTotal;
    }
}
