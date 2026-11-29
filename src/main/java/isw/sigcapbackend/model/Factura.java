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
 * Subtipo concreto Factura (LSP sobre Comprobante).
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder
@ToString(callSuper = true)
@Entity
@Table(name = "factura")
@PrimaryKeyJoinColumn(name = "num_comprobante")
public class Factura extends Comprobante {

    @Column(name = "ruc", nullable = false, length = 11)
    private String ruc;

    @PrePersist
    protected void asignarTipoFactura() {
        setTipo(TipoComprobante.FACTURA);
    }

    @Override
    public String getDocumentoCliente() {
        return ruc;
    }

    @Override
    public String getSerieCorrelativo() {
        long numero = getNumComprobante() != null ? getNumComprobante() : 0L;
        return String.format("F001-%06d", numero);
    }
}
