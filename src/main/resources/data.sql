-- Datos semilla idempotentes para PostgreSQL (SIGCAP - CUS 2.1)

INSERT INTO sede (id_sede, nombre, direccion, telefono) VALUES
    (1, 'Sede Lima Centro', 'Av. Garcilaso de la Vega 1240, Cercado de Lima', '01-3304500'),
    (2, 'Sede San Miguel', 'Av. La Marina 2150, San Miguel', '01-4527800')
ON CONFLICT (id_sede) DO NOTHING;

INSERT INTO consultorio (id_consultorio, id_sede, numero, piso) VALUES
    (1, 1, 3, 2),
    (2, 1, 5, 3),
    (3, 2, 2, 1)
ON CONFLICT (id_consultorio) DO NOTHING;

INSERT INTO especialidad (id_especialidad, nombre, descripcion, tarifa_base) VALUES
    (1, 'Ansiedad y Estres', 'Terapia con enfoque en regulacion emocional y manejo del estres.', 127.12),
    (2, 'Depresion', 'Acompanamiento psicoterapeutico para recuperacion emocional y rutinas saludables.', 135.59),
    (3, 'Terapia de Pareja', 'Sesiones orientadas a fortalecer el dialogo, acuerdos y vinculos afectivos.', 169.49)
ON CONFLICT (id_especialidad) DO NOTHING;

INSERT INTO persona (id_persona, dni, nombres, apellidos, telefono, tipo) VALUES
    (1, '40123456', 'Adriel', 'Mendoza', '987654321', 'MEDICO'),
    (2, '40987654', 'Valeria', 'Rojas', '987111222', 'MEDICO'),
    (3, '71234567', 'Juan', 'Perez', '999000111', 'PACIENTE'),
    (4, '07451234', 'Maria', 'Gonzalez', '999222333', 'PACIENTE')
ON CONFLICT (id_persona) DO NOTHING;

INSERT INTO medico (id_medico, id_especialidad) VALUES
    (1, 1),
    (2, 2)
ON CONFLICT (id_medico) DO NOTHING;

INSERT INTO paciente (id_paciente) VALUES
    (3),
    (4)
ON CONFLICT (id_paciente) DO NOTHING;

INSERT INTO horario_medico (id_horario, id_medico, id_consultorio, dia, hora_inicio, hora_fin, disponible) VALUES
    (1, 1, 1, 'LUNES', '09:00:00', '13:00:00', TRUE),
    (2, 1, 1, 'MIERCOLES', '09:00:00', '13:00:00', TRUE),
    (3, 2, 2, 'MARTES', '15:00:00', '18:00:00', TRUE),
    (4, 2, 3, 'JUEVES', '15:00:00', '18:00:00', TRUE)
ON CONFLICT (id_horario) DO NOTHING;

SELECT setval(pg_get_serial_sequence('sede', 'id_sede'), COALESCE((SELECT MAX(id_sede) FROM sede), 1), (SELECT COUNT(*) > 0 FROM sede));
SELECT setval(pg_get_serial_sequence('consultorio', 'id_consultorio'), COALESCE((SELECT MAX(id_consultorio) FROM consultorio), 1), (SELECT COUNT(*) > 0 FROM consultorio));
SELECT setval(pg_get_serial_sequence('especialidad', 'id_especialidad'), COALESCE((SELECT MAX(id_especialidad) FROM especialidad), 1), (SELECT COUNT(*) > 0 FROM especialidad));
SELECT setval(pg_get_serial_sequence('persona', 'id_persona'), COALESCE((SELECT MAX(id_persona) FROM persona), 1), (SELECT COUNT(*) > 0 FROM persona));
SELECT setval(pg_get_serial_sequence('horario_medico', 'id_horario'), COALESCE((SELECT MAX(id_horario) FROM horario_medico), 1), (SELECT COUNT(*) > 0 FROM horario_medico));
SELECT setval(pg_get_serial_sequence('cita', 'codigo_cita'), COALESCE((SELECT MAX(codigo_cita) FROM cita), 1), (SELECT COUNT(*) > 0 FROM cita));
SELECT setval(pg_get_serial_sequence('deuda', 'id_deuda'), COALESCE((SELECT MAX(id_deuda) FROM deuda), 1), (SELECT COUNT(*) > 0 FROM deuda));
SELECT setval(pg_get_serial_sequence('comprobante', 'num_comprobante'), COALESCE((SELECT MAX(num_comprobante) FROM comprobante), 1), (SELECT COUNT(*) > 0 FROM comprobante));