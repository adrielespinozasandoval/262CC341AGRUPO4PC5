package isw.sigcapbackend.mapper;

import isw.sigcapbackend.dto.response.HorarioDisponibleResponseDTO;
import isw.sigcapbackend.model.Consultorio;
import isw.sigcapbackend.model.Especialidad;
import isw.sigcapbackend.model.HorarioMedico;
import isw.sigcapbackend.model.Medico;
import isw.sigcapbackend.model.Sede;
import org.springframework.stereotype.Component;

@Component
public class HorarioMedicoMapper {

    public HorarioDisponibleResponseDTO toDTO(HorarioMedico horario) {
        if (horario == null) {
            return null;
        }
        Medico medico = horario.getMedico();
        Especialidad especialidad = medico.getEspecialidad();
        Consultorio consultorio = horario.getConsultorio();
        Sede sede = consultorio.getSede();

        return HorarioDisponibleResponseDTO.builder()
                .idHorario(horario.getIdHorario())
                .dia(horario.getDia())
                .horaInicio(horario.getHoraInicio())
                .horaFin(horario.getHoraFin())
                .disponible(horario.getDisponible())
                .idMedico(medico.getIdPersona())
                .nombreMedico(medico.getNombreCompleto())
                .idEspecialidad(especialidad.getIdEspecialidad())
                .nombreEspecialidad(especialidad.getNombre())
                .tarifaBase(especialidad.getTarifaBase())
                .idSede(sede.getIdSede())
                .nombreSede(sede.getNombre())
                .idConsultorio(consultorio.getIdConsultorio())
                .numeroConsultorio(consultorio.getNumero())
                .pisoConsultorio(consultorio.getPiso())
                .ubicacionConsultorio(consultorio.obtenerEtiquetaUbicacion())
                .build();
    }
}
