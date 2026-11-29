package isw.sigcapbackend.model;

import isw.sigcapbackend.model.enums.TipoPersona;
import jakarta.persistence.Entity;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PrimaryKeyJoinColumn;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;
import lombok.experimental.SuperBuilder;

/**
 * Entidad Paciente (subtipo de Persona bajo LSP).
 */
@Getter
@Setter
@NoArgsConstructor
@SuperBuilder
@ToString(callSuper = true)
@Entity
@Table(name = "paciente")
@PrimaryKeyJoinColumn(name = "id_paciente")
public class Paciente extends Persona {

    @PrePersist
    protected void asignarTipoPaciente() {
        setTipo(TipoPersona.PACIENTE);
    }
}
