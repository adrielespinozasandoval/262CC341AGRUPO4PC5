package isw.sigcapbackend.model.enums;

import java.time.DayOfWeek;
import java.time.LocalDate;

public enum DiaSemana {
    LUNES(DayOfWeek.MONDAY),
    MARTES(DayOfWeek.TUESDAY),
    MIERCOLES(DayOfWeek.WEDNESDAY),
    JUEVES(DayOfWeek.THURSDAY),
    VIERNES(DayOfWeek.FRIDAY),
    SABADO(DayOfWeek.SATURDAY),
    DOMINGO(DayOfWeek.SUNDAY);

    private final DayOfWeek dayOfWeek;

    DiaSemana(DayOfWeek dayOfWeek) {
        this.dayOfWeek = dayOfWeek;
    }

    public DayOfWeek getDayOfWeek() {
        return dayOfWeek;
    }

    public static DiaSemana fromLocalDate(LocalDate fecha) {
        if (fecha == null) {
            throw new IllegalArgumentException("La fecha no puede ser nula para determinar el dia de la semana.");
        }
        DayOfWeek target = fecha.getDayOfWeek();
        for (DiaSemana dia : values()) {
            if (dia.dayOfWeek == target) {
                return dia;
            }
        }
        throw new IllegalArgumentException("Dia de semana no soportado: " + target);
    }
}
