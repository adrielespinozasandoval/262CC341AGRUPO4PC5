package isw.sigcapbackend.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import isw.sigcapbackend.dto.response.HorarioDisponibleResponseDTO;
import isw.sigcapbackend.dto.response.VerificacionDisponibilidadResponseDTO;
import isw.sigcapbackend.service.HorarioConsultaService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

@RestController
@RequestMapping("/api/v1/horarios")
@CrossOrigin(origins = "*")
@Tag(name = "CUS 2.3 - Consultar Horarios", description = "Consulta de bloques horarios medicos y verificacion de cruces")
public class HorarioMedicoController {

    private final Logger logger = LoggerFactory.getLogger(this.getClass());

    private final HorarioConsultaService horarioConsultaService;

    public HorarioMedicoController(HorarioConsultaService horarioConsultaService) {
        this.horarioConsultaService = horarioConsultaService;
    }

    @GetMapping("/disponibles")
    @Operation(summary = "Consultar bloques horarios disponibles (CUS 2.3)")
    public ResponseEntity<List<HorarioDisponibleResponseDTO>> consultarHorariosDisponibles(
            @RequestParam(required = false) Long idEspecialidad,
            @RequestParam(required = false) Long idMedico,
            @RequestParam(required = false) Long idSede,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fecha) {
        logger.info(">consultarHorariosDisponibles idEspecialidad={} idMedico={} idSede={} fecha={}",
                idEspecialidad, idMedico, idSede, fecha);
        return ResponseEntity.ok(
                horarioConsultaService.consultarHorariosDisponibles(idEspecialidad, idMedico, idSede, fecha));
    }

    @GetMapping("/{idHorario}/disponibilidad")
    @Operation(summary = "Verificar disponibilidad puntual y ausencia de cruces para un horario, fecha y hora")
    public ResponseEntity<VerificacionDisponibilidadResponseDTO> verificarDisponibilidad(
            @PathVariable Long idHorario,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fecha,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.TIME) LocalTime horaInicio) {
        logger.info(">verificarDisponibilidad idHorario={} fecha={} horaInicio={}", idHorario, fecha, horaInicio);
        return ResponseEntity.ok(horarioConsultaService.verificarDisponibilidad(idHorario, fecha, horaInicio));
    }
}
