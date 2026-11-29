package isw.sigcapbackend.observer;

import isw.sigcapbackend.model.Cita;
import isw.sigcapbackend.model.Deuda;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

@Component
public class CitaNotificadorSubject implements CitaSujetoObservable {

    private final List<CitaObservador> observadores = new CopyOnWriteArrayList<>();

    public CitaNotificadorSubject(List<CitaObservador> observadoresIniciales) {
        if (observadoresIniciales != null) {
            this.observadores.addAll(observadoresIniciales);
        }
    }

    @Override
    public void agregarObservador(CitaObservador observador) {
        if (observador != null && !observadores.contains(observador)) {
            observadores.add(observador);
        }
    }

    @Override
    public void eliminarObservador(CitaObservador observador) {
        observadores.remove(observador);
    }

    @Override
    public void notificarObservadores(Cita cita, Deuda deuda) {
        for (CitaObservador observador : observadores) {
            observador.actualizar(cita, deuda);
        }
    }
}
