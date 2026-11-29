package isw.sigcapbackend.observer;

import isw.sigcapbackend.model.Cita;
import isw.sigcapbackend.model.Deuda;

/**
 * Interfaz Subject (GoF Observer) siguiendo SujetoObservable de 262CC341ProjectDesignPatterns.
 */
public interface CitaSujetoObservable {
    void agregarObservador(CitaObservador observador);

    void eliminarObservador(CitaObservador observador);

    void notificarObservadores(Cita cita, Deuda deuda);
}
