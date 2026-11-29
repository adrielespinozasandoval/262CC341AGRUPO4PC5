package isw.sigcapbackend.mapper;

import isw.sigcapbackend.dto.response.CitaResponseDTO;
import isw.sigcapbackend.model.Cita;
import isw.sigcapbackend.model.Consultorio;
import isw.sigcapbackend.model.HorarioMedico;
import isw.sigcapbackend.model.Medico;
import isw.sigcapbackend.model.Paciente;
import isw.sigcapbackend.model.Sede;
import org.springframework.stereotype.Component;

@Component
public class CitaMapper {

    public CitaResponseDTO toDTO(Cita cita) {
        if (cita == null) {
            return null;
        }
        Paciente paciente = cita.getPaciente();
        Medico medico = cita.getMedico();
        HorarioMedico horario = cita.getHorarioMedico();
        Consultorio consultorio = horario.getConsultorio();
        Sede sede = consultorio.getSede();

        return CitaResponseDTO.builder()
                .codigoCita(cita.getCodigoCita())
                .fechaCita(cita.getFechaCita())
                .horaInicio(cita.getHoraInicio())
                .motivoServicio(cita.getMotivoServicio())
                .prioridad(cita.getPrioridad())
                .estadoActual(cita.getEstadoActual())
                .idPaciente(paciente.getIdPersona())
                .dniPaciente(paciente.getDni())
                .nombrePaciente(paciente.getNombreCompleto())
                .idMedico(medico.getIdPersona())
                .nombreMedico(medico.getNombreCompleto())
                .especialidad(medico.getEspecialidad().getNombre())
                .idHorario(horario.getIdHorario())
                .idSede(sede.getIdSede())
                .nombreSede(sede.getNombre())
                .numeroConsultorio(consultorio.getNumero())
                .pisoConsultorio(consultorio.getPiso())
                .ubicacionConsultorio(cita.obtenerUbicacionConsultorio())
                .build();
    }
}
