package isw.sigcapbackend.observer;

import isw.sigcapbackend.model.Cita;
import isw.sigcapbackend.model.Deuda;

/**
 * Interfaz Observer (GoF) siguiendo el esquema de 262CC341ProjectDesignPatterns.
 */
public interface CitaObservador {
    void actualizar(Cita cita, Deuda deuda);
}
