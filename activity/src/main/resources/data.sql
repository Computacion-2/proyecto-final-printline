-- ============================================
-- DATOS INICIALES PARA LA APLICACIÓN
-- ============================================

-- ============================================
-- 1. PERMISOS DEL SISTEMA
-- ============================================
INSERT INTO system_permissions (permission_name, resource_name, action_name, description_text) VALUES
                                                                                                   ('CREATE_ROUTINE', 'ROUTINE', 'CREATE', 'Crear rutinas de ejercicio'),
                                                                                                   ('VIEW_ROUTINES', 'ROUTINE', 'READ', 'Ver rutinas'),
                                                                                                   ('UPDATE_ROUTINE', 'ROUTINE', 'UPDATE', 'Actualizar rutinas'),
                                                                                                   ('DELETE_ROUTINE', 'ROUTINE', 'DELETE', 'Eliminar rutinas'),
                                                                                                   ('CREATE_EXERCISE', 'EXERCISE', 'CREATE', 'Crear ejercicios'),
                                                                                                   ('VIEW_EXERCISES', 'EXERCISE', 'READ', 'Ver ejercicios'),
                                                                                                   ('UPDATE_EXERCISE', 'EXERCISE', 'UPDATE', 'Actualizar ejercicios'),
                                                                                                   ('DELETE_EXERCISE', 'EXERCISE', 'DELETE', 'Eliminar ejercicios'),
                                                                                                   ('MANAGE_USERS', 'USER', 'MANAGE', 'Gestionar usuarios'),
                                                                                                   ('VIEW_USERS', 'USER', 'READ', 'Ver usuarios'),
                                                                                                   ('CREATE_EVENT', 'EVENT', 'CREATE', 'Crear eventos'),
                                                                                                   ('VIEW_EVENTS', 'EVENT', 'READ', 'Ver eventos'),
                                                                                                   ('UPDATE_EVENT', 'EVENT', 'UPDATE', 'Actualizar eventos'),
                                                                                                   ('DELETE_EVENT', 'EVENT', 'DELETE', 'Eliminar eventos'),
                                                                                                   ('ASSIGN_TRAINERS', 'ASSIGNMENT', 'ASSIGN', 'Asignar entrenadores a usuarios'),
                                                                                                   ('VIEW_REPORTS', 'REPORT', 'READ', 'Ver reportes'),
                                                                                                   ('GENERATE_REPORTS', 'REPORT', 'CREATE', 'Generar reportes'),
                                                                                                   ('VIEW_PROGRESS', 'PROGRESS', 'READ', 'Ver progreso de usuarios'),
                                                                                                   ('RECORD_PROGRESS', 'PROGRESS', 'CREATE', 'Registrar progreso'),
                                                                                                   ('SEND_MESSAGES', 'MESSAGE', 'CREATE', 'Enviar mensajes'),
                                                                                                   ('VIEW_MESSAGES', 'MESSAGE', 'READ', 'Ver mensajes'),
                                                                                                   ('RECEIVE_NOTIFICATIONS', 'NOTIFICATION', 'READ', 'Recibir notificaciones'),
                                                                                                   ('MANAGE_SPACES', 'SPACE', 'MANAGE', 'Gestionar espacios deportivos'),
                                                                                                   ('VIEW_SPACES', 'SPACE', 'READ', 'Ver espacios deportivos');

-- ============================================
-- 2. ROLES DEL SISTEMA
-- ============================================
INSERT INTO roles (name, description, active) VALUES
                                                  ('STUDENT', 'Estudiante universitario - puede crear rutinas y registrar progreso', 1),
                                                  ('EMPLOYEE', 'Colaborador/empleado - puede crear rutinas y registrar progreso', 1),
                                                  ('TRAINER', 'Entrenador certificado - puede ver progreso de usuarios asignados y crear recomendaciones', 1),
                                                  ('ADMIN', 'Administrador del sistema - gestión completa de la plataforma', 1);

-- ============================================
-- 3. ASIGNACIÓN DE PERMISOS A ROLES
-- ============================================

-- Permisos para STUDENT
INSERT INTO role_permissions (role_id, permission_id)
SELECT r.id, p.id
FROM roles r, system_permissions p
WHERE r.name = 'STUDENT'
  AND p.permission_name IN (
                            'CREATE_ROUTINE', 'VIEW_ROUTINES', 'UPDATE_ROUTINE', 'DELETE_ROUTINE',
                            'VIEW_EXERCISES', 'RECORD_PROGRESS', 'VIEW_PROGRESS',
                            'VIEW_EVENTS', 'VIEW_MESSAGES', 'SEND_MESSAGES',
                            'RECEIVE_NOTIFICATIONS', 'VIEW_SPACES'
    );

-- Permisos para EMPLOYEE (mismos que STUDENT)
INSERT INTO role_permissions (role_id, permission_id)
SELECT r.id, p.id
FROM roles r, system_permissions p
WHERE r.name = 'EMPLOYEE'
  AND p.permission_name IN (
                            'CREATE_ROUTINE', 'VIEW_ROUTINES', 'UPDATE_ROUTINE', 'DELETE_ROUTINE',
                            'VIEW_EXERCISES', 'RECORD_PROGRESS', 'VIEW_PROGRESS',
                            'VIEW_EVENTS', 'VIEW_MESSAGES', 'SEND_MESSAGES',
                            'RECEIVE_NOTIFICATIONS', 'VIEW_SPACES'
    );

-- Permisos para TRAINER (hereda de STUDENT + extras)
INSERT INTO role_permissions (role_id, permission_id)
SELECT r.id, p.id
FROM roles r, system_permissions p
WHERE r.name = 'TRAINER'
  AND p.permission_name IN (
                            'CREATE_ROUTINE', 'VIEW_ROUTINES', 'UPDATE_ROUTINE', 'DELETE_ROUTINE',
                            'CREATE_EXERCISE', 'VIEW_EXERCISES', 'UPDATE_EXERCISE',
                            'VIEW_USERS', 'ASSIGN_TRAINERS',
                            'VIEW_PROGRESS', 'VIEW_REPORTS',
                            'VIEW_EVENTS', 'VIEW_MESSAGES', 'SEND_MESSAGES',
                            'RECEIVE_NOTIFICATIONS', 'VIEW_SPACES'
    );

-- Permisos para ADMIN (todos los permisos)
INSERT INTO role_permissions (role_id, permission_id)
SELECT r.id, p.id
FROM roles r, system_permissions p
WHERE r.name = 'ADMIN';

-- ============================================
-- 4. USUARIOS DE PRUEBA
-- ============================================
-- Nota: En producción usar BCrypt para passwords
-- Password para todos: "password123"
INSERT INTO users (email, password_hash, name, registration_date, active) VALUES
                                                                              ('estudiante@icesi.edu.co', '$2a$10$your_hashed_password_here', 'Juan Estudiante', CURRENT_TIMESTAMP(), 1),
                                                                              ('empleado@icesi.edu.co', '$2a$10$your_hashed_password_here', 'Maria Empleada', CURRENT_TIMESTAMP(), 1),
                                                                              ('entrenador@icesi.edu.co', '$2a$10$your_hashed_password_here', 'Carlos Entrenador', CURRENT_TIMESTAMP(), 1),
                                                                              ('admin@icesi.edu.co', '$2a$10$your_hashed_password_here', 'Ana Administradora', CURRENT_TIMESTAMP(), 1);

-- ============================================
-- 5. ASIGNACIÓN DE ROLES A USUARIOS
-- ============================================
-- Asignar rol STUDENT a estudiante
INSERT INTO user_roles (user_id, role_id, assigned_date, is_active)
SELECT u.id, r.id, CURRENT_TIMESTAMP(), 1
FROM users u, roles r
WHERE u.email = 'estudiante@icesi.edu.co' AND r.name = 'STUDENT';

-- Asignar rol EMPLOYEE a empleado
INSERT INTO user_roles (user_id, role_id, assigned_date, is_active)
SELECT u.id, r.id, CURRENT_TIMESTAMP(), 1
FROM users u, roles r
WHERE u.email = 'empleado@icesi.edu.co' AND r.name = 'EMPLOYEE';

-- Asignar rol TRAINER a entrenador
INSERT INTO user_roles (user_id, role_id, assigned_date, is_active)
SELECT u.id, r.id, CURRENT_TIMESTAMP(), 1
FROM users u, roles r
WHERE u.email = 'entrenador@icesi.edu.co' AND r.name = 'TRAINER';

-- Asignar rol ADMIN a admin
INSERT INTO user_roles (user_id, role_id, assigned_date, is_active)
SELECT u.id, r.id, CURRENT_TIMESTAMP(), 1
FROM users u, roles r
WHERE u.email = 'admin@icesi.edu.co' AND r.name = 'ADMIN';

-- ============================================
-- 6. ESPACIOS DEPORTIVOS
-- ============================================
INSERT INTO spaces (space_name, space_type, space_location, capacity_num, equipment_desc, opening_time, closing_time, is_active, requires_booking) VALUES
                                                                                                                                                       ('Gimnasio Principal', 'GYM', 'Edificio Deportes - Piso 1', 50, 'Máquinas de pesas, cardio, área funcional', '06:00:00', '22:00:00', 1, 0),
                                                                                                                                                       ('Cancha Múltiple', 'COURT', 'Edificio Deportes - Exterior', 30, 'Baloncesto, voleibol, microfútbol', '08:00:00', '20:00:00', 1, 1),
                                                                                                                                                       ('Salón de Yoga', 'CLASSROOM', 'Bienestar Universitario', 20, 'Colchonetas, bloques, mantas', '07:00:00', '19:00:00', 1, 1),
                                                                                                                                                       ('Piscina', 'POOL', 'Complejo Acuático', 15, 'Carriles, área de enseñanza', '06:00:00', '18:00:00', 1, 1),
                                                                                                                                                       ('Zona de Crossfit', 'GYM', 'Edificio Deportes - Piso 2', 25, 'Boxes, barras, pesas olímpicas', '07:00:00', '21:00:00', 1, 0);

-- ============================================
-- 7. EJERCICIOS PREDEFINIDOS
-- ============================================
-- Asumiendo que el admin tiene ID 4
INSERT INTO exercises (exercise_name, exercise_type, exercise_desc, estimated_duration, difficulty_level, video_url, image_url, is_active, is_predefined, created_by_user_id) VALUES
                                                                                                                                                                                  ('Press de Banca', 'STRENGTH', 'Ejercicio para pecho con barra', 45, 'MEDIUM', 'https://youtu.be/benchpress', '/images/benchpress.jpg', 1, 1, 4),
                                                                                                                                                                                  ('Sentadilla', 'STRENGTH', 'Ejercicio para piernas con barra', 45, 'MEDIUM', 'https://youtu.be/squat', '/images/squat.jpg', 1, 1, 4),
                                                                                                                                                                                  ('Peso Muerto', 'STRENGTH', 'Ejercicio para espalda baja y piernas', 60, 'HIGH', 'https://youtu.be/deadlift', '/images/deadlift.jpg', 1, 1, 4),
                                                                                                                                                                                  ('Carrera Continua', 'CARDIO', 'Correr a ritmo constante', 30, 'LOW', 'https://youtu.be/running', '/images/running.jpg', 1, 1, 4),
                                                                                                                                                                                  ('Estocadas', 'STRENGTH', 'Ejercicio para piernas', 30, 'LOW', 'https://youtu.be/lunges', '/images/lunges.jpg', 1, 1, 4),
                                                                                                                                                                                  ('Plancha', 'MOBILITY', 'Ejercicio para core', 15, 'LOW', 'https://youtu.be/plank', '/images/plank.jpg', 1, 1, 4),
                                                                                                                                                                                  ('Flexiones', 'STRENGTH', 'Ejercicio para pecho y brazos', 20, 'MEDIUM', 'https://youtu.be/pushups', '/images/pushups.jpg', 1, 1, 4),
                                                                                                                                                                                  ('Dominadas', 'STRENGTH', 'Ejercicio para espalda', 30, 'HIGH', 'https://youtu.be/pullups', '/images/pullups.jpg', 1, 1, 4),
                                                                                                                                                                                  ('Burpees', 'CARDIO', 'Ejercicio de alta intensidad', 15, 'HIGH', 'https://youtu.be/burpees', '/images/burpees.jpg', 1, 1, 4),
                                                                                                                                                                                  ('Yoga - Saludo al Sol', 'MOBILITY', 'Secuencia de yoga', 20, 'LOW', 'https://youtu.be/sun', '/images/sun.jpg', 1, 1, 4);

-- ============================================
-- 8. RUTINAS PREDISEÑADAS (TEMPLATES)
-- ============================================
-- Rutina 1: Full Body (creada por entrenador con ID 3)
INSERT INTO routines (routine_name, routine_desc, is_template, creation_date, start_date, end_date, is_active, weekly_frequency, owner_user_id, created_by_user_id) VALUES
    ('Full Body Principiantes', 'Rutina completa para empezar', 1, CURRENT_TIMESTAMP(), CURRENT_DATE(), DATEADD('MONTH', 1, CURRENT_DATE()), 1, 3, 3, 3);

-- Detalles de la rutina Full Body
INSERT INTO routine_details (order_number, repetitions, sets_number, week_day, rest_seconds, weight_value, notes_text, routine_id, exercise_id)
SELECT 1, 12, 3, 'MONDAY', 60, NULL, 'Controlar respiración', r.id, e.id
FROM routines r, exercises e
WHERE r.routine_name = 'Full Body Principiantes' AND e.exercise_name = 'Press de Banca';

INSERT INTO routine_details (order_number, repetitions, sets_number, week_day, rest_seconds, weight_value, notes_text, routine_id, exercise_id)
SELECT 2, 15, 3, 'MONDAY', 60, NULL, 'Mantener espalda recta', r.id, e.id
FROM routines r, exercises e
WHERE r.routine_name = 'Full Body Principiantes' AND e.exercise_name = 'Sentadilla';

INSERT INTO routine_details (order_number, repetitions, sets_number, week_day, rest_seconds, weight_value, notes_text, routine_id, exercise_id)
SELECT 3, 10, 3, 'MONDAY', 60, NULL, 'No arquear la espalda', r.id, e.id
FROM routines r, exercises e
WHERE r.routine_name = 'Full Body Principiantes' AND e.exercise_name = 'Peso Muerto';

-- Rutina 2: Cardio (creada por entrenador con ID 3)
INSERT INTO routines (routine_name, routine_desc, is_template, creation_date, start_date, end_date, is_active, weekly_frequency, owner_user_id, created_by_user_id) VALUES
    ('Cardio Quema Grasa', 'Rutina cardiovascular intensa', 1, CURRENT_TIMESTAMP(), CURRENT_DATE(), DATEADD('MONTH', 1, CURRENT_DATE()), 1, 4, 3, 3);

-- Detalles de la rutina Cardio
INSERT INTO routine_details (order_number, repetitions, sets_number, week_day, rest_seconds, weight_value, notes_text, routine_id, exercise_id)
SELECT 1, 30, 3, 'WEDNESDAY', 30, NULL, 'Máxima intensidad', r.id, e.id
FROM routines r, exercises e
WHERE r.routine_name = 'Cardio Quema Grasa' AND e.exercise_name = 'Burpees';

INSERT INTO routine_details (order_number, repetitions, sets_number, week_day, rest_seconds, weight_value, notes_text, routine_id, exercise_id)
SELECT 2, 20, 3, 'WEDNESDAY', 30, NULL, 'Mantener ritmo', r.id, e.id
FROM routines r, exercises e
WHERE r.routine_name = 'Cardio Quema Grasa' AND e.exercise_name = 'Carrera Continua';

-- ============================================
-- 9. ASIGNACIONES DE ENTRENADORES
-- ============================================
-- Asignar entrenador (ID 3) a estudiante (ID 1)
INSERT INTO trainer_assignments (assignment_date, end_date, is_active, notes_text, trainer_user_id, user_id) VALUES
    (CURRENT_TIMESTAMP(), NULL, 1, 'Asignación inicial', 3, 1);

-- Asignar entrenador (ID 3) a empleado (ID 2)
INSERT INTO trainer_assignments (assignment_date, end_date, is_active, notes_text, trainer_user_id, user_id) VALUES
    (CURRENT_TIMESTAMP(), NULL, 1, 'Asignación inicial', 3, 2);

-- ============================================
-- 10. EVENTOS DE EJEMPLO
-- ============================================
INSERT INTO events (event_name, event_desc, event_type, event_date, duration_minutes, max_capacity, current_enrolled, event_status, requires_registration, creation_date, image_url, price_amount, created_by_user_id, space_id)
SELECT
    'Clase de Yoga', 'Clase de yoga para todos los niveles', 'CLASS',
    TIMESTAMPADD('DAY', 2, CURRENT_TIMESTAMP()), 60, 20, 0, 'SCHEDULED', 1,
    CURRENT_TIMESTAMP(), '/images/yoga.jpg', 0, 4, s.id
FROM spaces s WHERE s.space_name = 'Salón de Yoga';

INSERT INTO events (event_name, event_desc, event_type, event_date, duration_minutes, max_capacity, current_enrolled, event_status, requires_registration, creation_date, image_url, price_amount, created_by_user_id, space_id)
SELECT
    'Torneo de Baloncesto', 'Torneo interuniversitario', 'TOURNAMENT',
    TIMESTAMPADD('DAY', 5, CURRENT_TIMESTAMP()), 240, 50, 0, 'SCHEDULED', 1,
    CURRENT_TIMESTAMP(), '/images/basketball.jpg', 0, 4, s.id
FROM spaces s WHERE s.space_name = 'Cancha Múltiple';

INSERT INTO events (event_name, event_desc, event_type, event_date, duration_minutes, max_capacity, current_enrolled, event_status, requires_registration, creation_date, image_url, price_amount, created_by_user_id, space_id)
SELECT
    'Taller de Nutrición', 'Consejos para alimentación saludable', 'WORKSHOP',
    TIMESTAMPADD('DAY', 3, CURRENT_TIMESTAMP()), 90, 30, 0, 'SCHEDULED', 1,
    CURRENT_TIMESTAMP(), '/images/nutrition.jpg', 0, 4, NULL;

-- ============================================
-- 11. INSCRIPCIONES A EVENTOS (ejemplo)
-- ============================================
-- Estudiante se inscribe a clase de yoga
INSERT INTO event_registrations (registration_date, attended_flag, notification_sent, cancelled_flag, event_id, user_id)
SELECT CURRENT_TIMESTAMP(), NULL, 1, 0, e.id, u.id
FROM events e, users u
WHERE e.event_name = 'Clase de Yoga' AND u.email = 'estudiante@icesi.edu.co';

-- Empleado se inscribe a clase de yoga
INSERT INTO event_registrations (registration_date, attended_flag, notification_sent, cancelled_flag, event_id, user_id)
SELECT CURRENT_TIMESTAMP(), NULL, 1, 0, e.id, u.id
FROM events e, users u
WHERE e.event_name = 'Clase de Yoga' AND u.email = 'empleado@icesi.edu.co';

-- ============================================
-- 12. NOTIFICACIONES DE EJEMPLO
-- ============================================
-- Notificación del sistema a estudiante
INSERT INTO notifications (notification_type, notification_title, notification_content, send_date, read_flag, priority_level, recipient_user_id, sender_user_id)
SELECT 'SYSTEM', 'Bienvenido', '¡Bienvenido a la plataforma de actividad física!', CURRENT_TIMESTAMP(), 0, 'MEDIUM', u.id, NULL
FROM users u WHERE u.email = 'estudiante@icesi.edu.co';

-- Notificación del sistema a empleado
INSERT INTO notifications (notification_type, notification_title, notification_content, send_date, read_flag, priority_level, recipient_user_id, sender_user_id)
SELECT 'SYSTEM', 'Bienvenido', '¡Bienvenido a la plataforma de actividad física!', CURRENT_TIMESTAMP(), 0, 'MEDIUM', u.id, NULL
FROM users u WHERE u.email = 'empleado@icesi.edu.co';

-- Notificación de nuevo evento
INSERT INTO notifications (notification_type, notification_title, notification_content, send_date, read_flag, priority_level, recipient_user_id, sender_user_id)
SELECT 'EVENT', 'Nuevo Evento: Yoga', 'Se ha abierto una nueva clase de yoga', CURRENT_TIMESTAMP(), 0, 'HIGH', u.id, NULL
FROM users u WHERE u.email IN ('estudiante@icesi.edu.co', 'empleado@icesi.edu.co');

-- ============================================
-- 13. MENSAJES DE EJEMPLO
-- ============================================
-- Mensaje de entrenador a estudiante
INSERT INTO messages (message_content, send_date, read_flag, sender_user_id, receiver_user_id, parent_message_id)
SELECT 'Hola Juan, ¿cómo vas con tu rutina? Recuerda mantener la constancia.', CURRENT_TIMESTAMP(), 0, t.id, e.id, NULL
FROM users t, users e
WHERE t.email = 'entrenador@icesi.edu.co' AND e.email = 'estudiante@icesi.edu.co';

-- Mensaje de entrenador a empleado
INSERT INTO messages (message_content, send_date, read_flag, sender_user_id, receiver_user_id, parent_message_id)
SELECT 'Hola Maria, excelente progreso esta semana. Sigue así.', CURRENT_TIMESTAMP(), 0, t.id, e.id, NULL
FROM users t, users e
WHERE t.email = 'entrenador@icesi.edu.co' AND e.email = 'empleado@icesi.edu.co';

-- ============================================
-- 14. RECOMENDACIONES DE ENTRENADOR
-- ============================================
-- Recomendación para estudiante
INSERT INTO recommendations (recommendation_title, recommendation_date, recommendation_type, recommendation_content, read_flag, valid_until_date, trainer_user_id, user_id)
SELECT 'Aumentar intensidad', CURRENT_TIMESTAMP(), 'TIP', 'Te recomiendo aumentar el peso en press de banca la próxima semana', 0, DATEADD('MONTH', 1, CURRENT_DATE()), t.id, e.id
FROM users t, users e
WHERE t.email = 'entrenador@icesi.edu.co' AND e.email = 'estudiante@icesi.edu.co';

-- Recomendación para empleado
INSERT INTO recommendations (recommendation_title, recommendation_date, recommendation_type, recommendation_content, read_flag, valid_until_date, trainer_user_id, user_id)
SELECT 'Incluir cardio', CURRENT_TIMESTAMP(), 'TIP', 'Sería bueno que agregues 20 minutos de cardio después de tus rutinas', 0, DATEADD('MONTH', 1, CURRENT_DATE()), t.id, e.id
FROM users t, users e
WHERE t.email = 'entrenador@icesi.edu.co' AND e.email = 'empleado@icesi.edu.co';

-- ============================================
-- 15. REPORTES DE EJEMPLO
-- ============================================
-- Reporte para estudiante
INSERT INTO reports (generation_date, report_type, report_format, start_date, end_date, report_title, file_url, include_charts, user_id, generated_by_user_id)
SELECT CURRENT_TIMESTAMP(), 'WEEKLY', 'PDF', DATEADD('DAY', -7, CURRENT_DATE()), CURRENT_DATE(), 'Reporte Semanal - Estudiante', '/reports/student_weekly.pdf', 1, u.id, u.id
FROM users u WHERE u.email = 'estudiante@icesi.edu.co';

-- Reporte para empleado
INSERT INTO reports (generation_date, report_type, report_format, start_date, end_date, report_title, file_url, include_charts, user_id, generated_by_user_id)
SELECT CURRENT_TIMESTAMP(), 'WEEKLY', 'PDF', DATEADD('DAY', -7, CURRENT_DATE()), CURRENT_DATE(), 'Reporte Semanal - Empleado', '/reports/employee_weekly.pdf', 1, u.id, u.id
FROM users u WHERE u.email = 'empleado@icesi.edu.co';

-- ============================================
-- 16. SESIONES DE ENTRENAMIENTO Y PROGRESO (EJEMPLO)
-- ============================================
-- Sesión para estudiante
INSERT INTO workout_sessions (session_date, start_time, end_time, notes_text, user_id, routine_id)
SELECT CURRENT_DATE(), TIMESTAMPADD('HOUR', -2, CURRENT_TIMESTAMP()), CURRENT_TIMESTAMP(), 'Buena sesión', u.id, r.id
FROM users u, routines r
WHERE u.email = 'estudiante@icesi.edu.co' AND r.routine_name = 'Full Body Principiantes';

-- Progreso para la sesión
INSERT INTO progress (completed_sets, completed_reps, completed_time, weight_used, effort_level, notes_text, is_completed, heart_rate, distance_value, user_id, exercise_id, workout_session_id)
SELECT 3, 12, NULL, 50.0, 7, 'Bien ejecutado', 1, 140, NULL, u.id, e.id, ws.id
FROM users u, exercises e, workout_sessions ws
WHERE u.email = 'estudiante@icesi.edu.co'
  AND e.exercise_name = 'Press de Banca'
  AND ws.session_date = CURRENT_DATE()
  AND ws.user_id = u.id;

INSERT INTO progress (completed_sets, completed_reps, completed_time, weight_used, effort_level, notes_text, is_completed, heart_rate, distance_value, user_id, exercise_id, workout_session_id)
SELECT 3, 15, NULL, 60.0, 8, 'Piernas fuertes', 1, 145, NULL, u.id, e.id, ws.id
FROM users u, exercises e, workout_sessions ws
WHERE u.email = 'estudiante@icesi.edu.co'
  AND e.exercise_name = 'Sentadilla'
  AND ws.session_date = CURRENT_DATE()
  AND ws.user_id = u.id;

-- ============================================
-- 17. VERIFICACIÓN DE DATOS
-- ============================================
COMMIT;

-- Mostrar resumen de datos cargados
SELECT 'PERMISOS' AS TABLA, COUNT(*) AS TOTAL FROM system_permissions UNION ALL
SELECT 'ROLES', COUNT(*) FROM roles UNION ALL
SELECT 'USUARIOS', COUNT(*) FROM users UNION ALL
SELECT 'ESPACIOS', COUNT(*) FROM spaces UNION ALL
SELECT 'EJERCICIOS', COUNT(*) FROM exercises UNION ALL
SELECT 'RUTINAS', COUNT(*) FROM routines UNION ALL
SELECT 'EVENTOS', COUNT(*) FROM events;