package isw.sigcapbackend.model;

import isw.sigcapbackend.model.enums.TipoComprobante;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PrimaryKeyJoinColumn;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;
import lombok.experimental.SuperBuilder;

/**
 * Subtipo concreto Boleta (LSP sobre Comprobante).
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder
@ToString(callSuper = true)
@Entity
@Table(name = "boleta")
@PrimaryKeyJoinColumn(name = "num_comprobante")
public class Boleta extends Comprobante {

    @Column(name = "dni", nullable = false, length = 8)
    private String dni;

    @PrePersist
    protected void asignarTipoBoleta() {
        setTipo(TipoComprobante.BOLETA);
    }

    @Override
    public String getDocumentoCliente() {
        return dni;
    }

    @Override
    public String getSerieCorrelativo() {
        long numero = getNumComprobante() != null ? getNumComprobante() : 0L;
        return String.format("B001-%06d", numero);
    }
}
