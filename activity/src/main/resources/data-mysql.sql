-- ============================================
-- 1. PERMISOS DE LA APP
-- ============================================
INSERT IGNORE INTO system_permissions (permission_name, resource_name, action_name, description_text) VALUES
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
INSERT IGNORE INTO roles (name, description, active) VALUES
    ('STUDENT', 'Estudiante universitario - puede crear rutinas y registrar progreso', 1),
    ('EMPLOYEE', 'Colaborador/empleado - puede crear rutinas y registrar progreso', 1),
    ('TRAINER', 'Entrenador certificado - puede ver progreso de usuarios asignados y crear recomendaciones', 1),
    ('ADMIN', 'Administrador del sistema - gestión completa de la plataforma', 1);

-- ============================================
-- 3. ASIGNACIÓN DE PERMISOS A ROLES
-- ============================================

-- Permisos para STUDENT
INSERT IGNORE INTO role_permissions (role_id, permission_id)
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
INSERT IGNORE INTO role_permissions (role_id, permission_id)
SELECT r.id, p.id
FROM roles r, system_permissions p
WHERE r.name = 'EMPLOYEE'
  AND p.permission_name IN (
    'CREATE_ROUTINE', 'VIEW_ROUTINES', 'UPDATE_ROUTINE', 'DELETE_ROUTINE',
    'VIEW_EXERCISES', 'RECORD_PROGRESS', 'VIEW_PROGRESS',
    'VIEW_EVENTS', 'VIEW_MESSAGES', 'SEND_MESSAGES',
    'RECEIVE_NOTIFICATIONS', 'VIEW_SPACES'
  );

-- Permisos para TRAINER
INSERT IGNORE INTO role_permissions (role_id, permission_id)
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
INSERT IGNORE INTO role_permissions (role_id, permission_id)
SELECT r.id, p.id
FROM roles r, system_permissions p
WHERE r.name = 'ADMIN';

-- ============================================
-- 4. USUARIOS DE PRUEBA
-- ============================================
-- Password para todos: "password123"
INSERT IGNORE INTO users (email, password_hash, name, registration_date, active) VALUES
    ('estudiante@icesi.edu.co', '$2a$12$a7018Z4O5CWQUanVpR/69uNBnWG2gu9VTB9D8RkmH83FEeaTbDhgW', 'Juan Estudiante', NOW(), 1),
    ('empleado@icesi.edu.co',   '$2a$12$a7018Z4O5CWQUanVpR/69uNBnWG2gu9VTB9D8RkmH83FEeaTbDhgW', 'Maria Empleada', NOW(), 1),
    ('entrenador@icesi.edu.co', '$2a$12$a7018Z4O5CWQUanVpR/69uNBnWG2gu9VTB9D8RkmH83FEeaTbDhgW', 'Carlos Entrenador', NOW(), 1),
    ('admin@icesi.edu.co',      '$2a$12$a7018Z4O5CWQUanVpR/69uNBnWG2gu9VTB9D8RkmH83FEeaTbDhgW', 'Ana Administradora', NOW(), 1),
    ('pedro@icesi.edu.co',      '$2a$12$a7018Z4O5CWQUanVpR/69uNBnWG2gu9VTB9D8RkmH83FEeaTbDhgW', 'Pedro Martínez', NOW(), 1),
    ('laura@icesi.edu.co',      '$2a$12$a7018Z4O5CWQUanVpR/69uNBnWG2gu9VTB9D8RkmH83FEeaTbDhgW', 'Laura Gómez', NOW(), 1),
    ('andres@icesi.edu.co',     '$2a$12$a7018Z4O5CWQUanVpR/69uNBnWG2gu9VTB9D8RkmH83FEeaTbDhgW', 'Andrés Rodríguez', NOW(), 1),
    ('sofia@icesi.edu.co',      '$2a$12$a7018Z4O5CWQUanVpR/69uNBnWG2gu9VTB9D8RkmH83FEeaTbDhgW', 'Sofía Fernández', NOW(), 1);

-- También insertar los usuarios del CLAUDE.md (trainer1, student1, employee1)
INSERT IGNORE INTO users (email, password_hash, name, registration_date, active) VALUES
    ('trainer1@icesi.edu.co',  '$2a$12$a7018Z4O5CWQUanVpR/69uNBnWG2gu9VTB9D8RkmH83FEeaTbDhgW', 'Trainer Uno', NOW(), 1),
    ('student1@icesi.edu.co',  '$2a$12$a7018Z4O5CWQUanVpR/69uNBnWG2gu9VTB9D8RkmH83FEeaTbDhgW', 'Student Uno', NOW(), 1),
    ('employee1@icesi.edu.co', '$2a$12$a7018Z4O5CWQUanVpR/69uNBnWG2gu9VTB9D8RkmH83FEeaTbDhgW', 'Employee Uno', NOW(), 1);

-- ============================================
-- 5. ASIGNACION DE ROLES A USUARIOS
-- ============================================
INSERT IGNORE INTO user_roles (user_id, role_id, assigned_date, is_active)
SELECT u.id, r.id, NOW(), 1 FROM users u, roles r
WHERE u.email = 'estudiante@icesi.edu.co' AND r.name = 'STUDENT';

INSERT IGNORE INTO user_roles (user_id, role_id, assigned_date, is_active)
SELECT u.id, r.id, NOW(), 1 FROM users u, roles r
WHERE u.email = 'empleado@icesi.edu.co' AND r.name = 'EMPLOYEE';

INSERT IGNORE INTO user_roles (user_id, role_id, assigned_date, is_active)
SELECT u.id, r.id, NOW(), 1 FROM users u, roles r
WHERE u.email = 'entrenador@icesi.edu.co' AND r.name = 'TRAINER';

INSERT IGNORE INTO user_roles (user_id, role_id, assigned_date, is_active)
SELECT u.id, r.id, NOW(), 1 FROM users u, roles r
WHERE u.email = 'admin@icesi.edu.co' AND r.name = 'ADMIN';

INSERT IGNORE INTO user_roles (user_id, role_id, assigned_date, is_active)
SELECT u.id, r.id, NOW(), 1 FROM users u, roles r
WHERE u.email = 'pedro@icesi.edu.co' AND r.name = 'STUDENT';

INSERT IGNORE INTO user_roles (user_id, role_id, assigned_date, is_active)
SELECT u.id, r.id, NOW(), 1 FROM users u, roles r
WHERE u.email = 'laura@icesi.edu.co' AND r.name = 'EMPLOYEE';

INSERT IGNORE INTO user_roles (user_id, role_id, assigned_date, is_active)
SELECT u.id, r.id, NOW(), 1 FROM users u, roles r
WHERE u.email = 'andres@icesi.edu.co' AND r.name = 'STUDENT';

INSERT IGNORE INTO user_roles (user_id, role_id, assigned_date, is_active)
SELECT u.id, r.id, NOW(), 1 FROM users u, roles r
WHERE u.email = 'sofia@icesi.edu.co' AND r.name = 'STUDENT';

INSERT IGNORE INTO user_roles (user_id, role_id, assigned_date, is_active)
SELECT u.id, r.id, NOW(), 1 FROM users u, roles r
WHERE u.email = 'trainer1@icesi.edu.co' AND r.name = 'TRAINER';

INSERT IGNORE INTO user_roles (user_id, role_id, assigned_date, is_active)
SELECT u.id, r.id, NOW(), 1 FROM users u, roles r
WHERE u.email = 'student1@icesi.edu.co' AND r.name = 'STUDENT';

INSERT IGNORE INTO user_roles (user_id, role_id, assigned_date, is_active)
SELECT u.id, r.id, NOW(), 1 FROM users u, roles r
WHERE u.email = 'employee1@icesi.edu.co' AND r.name = 'EMPLOYEE';

-- ============================================
-- 6. ESPACIOS DEPORTIVOS
-- ============================================
INSERT IGNORE INTO spaces (space_name, space_type, space_location, capacity_num, equipment_desc, opening_time, closing_time, is_active, requires_booking) VALUES
    ('Gimnasio Principal', 'GYM',       'Edificio Deportes - Piso 1',  50, 'Máquinas de pesas, cardio, área funcional', '06:00:00', '22:00:00', 1, 0),
    ('Cancha Múltiple',    'COURT',     'Edificio Deportes - Exterior', 30, 'Baloncesto, voleibol, microfútbol',         '08:00:00', '20:00:00', 1, 1),
    ('Salón de Yoga',      'CLASSROOM', 'Bienestar Universitario',      20, 'Colchonetas, bloques, mantas',              '07:00:00', '19:00:00', 1, 1),
    ('Piscina',            'POOL',      'Complejo Acuático',            15, 'Carriles, área de enseñanza',               '06:00:00', '18:00:00', 1, 1),
    ('Zona de Crossfit',   'GYM',       'Edificio Deportes - Piso 2',   25, 'Boxes, barras, pesas olímpicas',            '07:00:00', '21:00:00', 1, 0);

-- ============================================
-- 7. EJERCICIOS PREDEFINIDOS
-- ============================================
INSERT IGNORE INTO exercises (exercise_name, exercise_type, exercise_desc, estimated_duration, difficulty_level, video_url, image_url, is_active, is_predefined, created_by_user_id) VALUES
    ('Press de Banca',       'STRENGTH', 'Ejercicio para pecho con barra',                45, 'MEDIUM', 'https://youtu.be/benchpress',      '/images/benchpress.jpg',    1, 1, (SELECT id FROM users WHERE email = 'admin@icesi.edu.co')),
    ('Sentadilla',           'STRENGTH', 'Ejercicio para piernas con barra',              45, 'MEDIUM', 'https://youtu.be/squat',            '/images/squat.jpg',         1, 1, (SELECT id FROM users WHERE email = 'admin@icesi.edu.co')),
    ('Peso Muerto',          'STRENGTH', 'Ejercicio para espalda baja y piernas',         60, 'HIGH',   'https://youtu.be/deadlift',         '/images/deadlift.jpg',      1, 1, (SELECT id FROM users WHERE email = 'admin@icesi.edu.co')),
    ('Carrera Continua',     'CARDIO',   'Correr a ritmo constante',                      30, 'LOW',    'https://youtu.be/running',          '/images/running.jpg',       1, 1, (SELECT id FROM users WHERE email = 'admin@icesi.edu.co')),
    ('Estocadas',            'STRENGTH', 'Ejercicio para piernas',                        30, 'LOW',    'https://youtu.be/lunges',           '/images/lunges.jpg',        1, 1, (SELECT id FROM users WHERE email = 'admin@icesi.edu.co')),
    ('Plancha',              'MOBILITY', 'Ejercicio para core',                           15, 'LOW',    'https://youtu.be/plank',            '/images/plank.jpg',         1, 1, (SELECT id FROM users WHERE email = 'admin@icesi.edu.co')),
    ('Flexiones',            'STRENGTH', 'Ejercicio para pecho y brazos',                 20, 'MEDIUM', 'https://youtu.be/pushups',          '/images/pushups.jpg',       1, 1, (SELECT id FROM users WHERE email = 'admin@icesi.edu.co')),
    ('Dominadas',            'STRENGTH', 'Ejercicio para espalda',                        30, 'HIGH',   'https://youtu.be/pullups',          '/images/pullups.jpg',       1, 1, (SELECT id FROM users WHERE email = 'admin@icesi.edu.co')),
    ('Burpees',              'CARDIO',   'Ejercicio de alta intensidad',                  15, 'HIGH',   'https://youtu.be/burpees',          '/images/burpees.jpg',       1, 1, (SELECT id FROM users WHERE email = 'admin@icesi.edu.co')),
    ('Yoga - Saludo al Sol', 'MOBILITY', 'Secuencia de yoga',                             20, 'LOW',    'https://youtu.be/sun',              '/images/sun.jpg',           1, 1, (SELECT id FROM users WHERE email = 'admin@icesi.edu.co')),
    ('Curl de Bíceps',       'STRENGTH', 'Ejercicio para brazos con mancuernas',          30, 'LOW',    'https://youtu.be/bicepcurl',        '/images/bicepcurl.jpg',     1, 1, (SELECT id FROM users WHERE email = 'admin@icesi.edu.co')),
    ('Extensión de Tríceps', 'STRENGTH', 'Ejercicio para tríceps con polea',              30, 'MEDIUM', 'https://youtu.be/tricep',           '/images/tricep.jpg',        1, 1, (SELECT id FROM users WHERE email = 'admin@icesi.edu.co')),
    ('Remo con Barra',       'STRENGTH', 'Ejercicio para espalda',                        45, 'MEDIUM', 'https://youtu.be/row',              '/images/row.jpg',           1, 1, (SELECT id FROM users WHERE email = 'admin@icesi.edu.co')),
    ('Prensa de Piernas',    'STRENGTH', 'Ejercicio para piernas en máquina',             40, 'MEDIUM', 'https://youtu.be/legpress',         '/images/legpress.jpg',      1, 1, (SELECT id FROM users WHERE email = 'admin@icesi.edu.co')),
    ('Elevaciones Laterales','STRENGTH', 'Ejercicio para hombros',                        25, 'LOW',    'https://youtu.be/lateralraise',     '/images/lateralraise.jpg',  1, 1, (SELECT id FROM users WHERE email = 'admin@icesi.edu.co')),
    ('Caminata en Cinta',    'CARDIO',   'Caminata a ritmo moderado',                     45, 'LOW',    'https://youtu.be/treadmill',        '/images/treadmill.jpg',     1, 1, (SELECT id FROM users WHERE email = 'admin@icesi.edu.co')),
    ('Ciclismo Estático',    'CARDIO',   'Bicicleta fija',                                40, 'MEDIUM', 'https://youtu.be/cycling',          '/images/cycling.jpg',       1, 1, (SELECT id FROM users WHERE email = 'admin@icesi.edu.co')),
    ('Elíptica',             'CARDIO',   'Máquina elíptica',                              35, 'MEDIUM', 'https://youtu.be/elliptical',       '/images/elliptical.jpg',    1, 1, (SELECT id FROM users WHERE email = 'admin@icesi.edu.co')),
    ('Yoga - Guerrero',      'MOBILITY', 'Postura de guerrero para fuerza y equilibrio',  25, 'MEDIUM', 'https://youtu.be/warrior',          '/images/warrior.jpg',       1, 1, (SELECT id FROM users WHERE email = 'admin@icesi.edu.co')),
    ('Yoga - Perro boca abajo','MOBILITY','Postura de estiramiento completo',             15, 'LOW',    'https://youtu.be/downdog',          '/images/downdog.jpg',       1, 1, (SELECT id FROM users WHERE email = 'admin@icesi.edu.co')),
    ('Sentadilla Búlgara',   'STRENGTH', 'Sentadilla unilateral',                         30, 'HIGH',   'https://youtu.be/bulgariansquat',   '/images/bulgariansquat.jpg',1, 1, (SELECT id FROM users WHERE email = 'admin@icesi.edu.co')),
    ('Peso Muerto Rumano',   'STRENGTH', 'Variante de peso muerto',                       45, 'HIGH',   'https://youtu.be/rdl',              '/images/rdl.jpg',           1, 1, (SELECT id FROM users WHERE email = 'admin@icesi.edu.co'));

-- ============================================
-- 8. RUTINAS PREDISEÑADAS
-- ============================================
INSERT IGNORE INTO routines (routine_name, routine_desc, is_template, creation_date, start_date, end_date, is_active, weekly_frequency, owner_user_id, created_by_user_id) VALUES
    ('Full Body Principiantes', 'Rutina completa para empezar',                   1, NOW(), CURDATE(), DATE_ADD(CURDATE(), INTERVAL 1 MONTH), 1, 3,
        (SELECT id FROM users WHERE email = 'entrenador@icesi.edu.co'),
        (SELECT id FROM users WHERE email = 'entrenador@icesi.edu.co')),
    ('Cardio Quema Grasa',      'Rutina cardiovascular intensa',                   1, NOW(), CURDATE(), DATE_ADD(CURDATE(), INTERVAL 1 MONTH), 1, 4,
        (SELECT id FROM users WHERE email = 'entrenador@icesi.edu.co'),
        (SELECT id FROM users WHERE email = 'entrenador@icesi.edu.co')),
    ('Piernas Poderosas',       'Rutina enfocada en piernas y glúteos',            1, NOW(), CURDATE(), DATE_ADD(CURDATE(), INTERVAL 1 MONTH), 1, 2,
        (SELECT id FROM users WHERE email = 'entrenador@icesi.edu.co'),
        (SELECT id FROM users WHERE email = 'entrenador@icesi.edu.co')),
    ('Espalda y Bíceps',        'Rutina de tracción',                              1, NOW(), CURDATE(), DATE_ADD(CURDATE(), INTERVAL 1 MONTH), 1, 2,
        (SELECT id FROM users WHERE email = 'entrenador@icesi.edu.co'),
        (SELECT id FROM users WHERE email = 'entrenador@icesi.edu.co')),
    ('HIIT Avanzado',           'Entrenamiento intervalado de alta intensidad',    1, NOW(), CURDATE(), DATE_ADD(CURDATE(), INTERVAL 1 MONTH), 1, 3,
        (SELECT id FROM users WHERE email = 'entrenador@icesi.edu.co'),
        (SELECT id FROM users WHERE email = 'entrenador@icesi.edu.co'));

-- Detalles rutina Full Body
INSERT IGNORE INTO routine_details (order_number, repetitions, sets_number, week_day, rest_seconds, weight_value, notes_text, routine_id, exercise_id)
SELECT 1, 12, 3, 'MONDAY', 60, NULL, 'Controlar respiración', r.id, e.id
FROM routines r, exercises e WHERE r.routine_name = 'Full Body Principiantes' AND e.exercise_name = 'Press de Banca';

INSERT IGNORE INTO routine_details (order_number, repetitions, sets_number, week_day, rest_seconds, weight_value, notes_text, routine_id, exercise_id)
SELECT 2, 15, 3, 'MONDAY', 60, NULL, 'Mantener espalda recta', r.id, e.id
FROM routines r, exercises e WHERE r.routine_name = 'Full Body Principiantes' AND e.exercise_name = 'Sentadilla';

INSERT IGNORE INTO routine_details (order_number, repetitions, sets_number, week_day, rest_seconds, weight_value, notes_text, routine_id, exercise_id)
SELECT 3, 10, 3, 'MONDAY', 60, NULL, 'No arquear la espalda', r.id, e.id
FROM routines r, exercises e WHERE r.routine_name = 'Full Body Principiantes' AND e.exercise_name = 'Peso Muerto';

-- Detalles rutina Cardio
INSERT IGNORE INTO routine_details (order_number, repetitions, sets_number, week_day, rest_seconds, weight_value, notes_text, routine_id, exercise_id)
SELECT 1, 30, 3, 'WEDNESDAY', 30, NULL, 'Máxima intensidad', r.id, e.id
FROM routines r, exercises e WHERE r.routine_name = 'Cardio Quema Grasa' AND e.exercise_name = 'Burpees';

INSERT IGNORE INTO routine_details (order_number, repetitions, sets_number, week_day, rest_seconds, weight_value, notes_text, routine_id, exercise_id)
SELECT 2, 20, 3, 'WEDNESDAY', 30, NULL, 'Mantener ritmo', r.id, e.id
FROM routines r, exercises e WHERE r.routine_name = 'Cardio Quema Grasa' AND e.exercise_name = 'Carrera Continua';

-- Detalles rutina Piernas
INSERT IGNORE INTO routine_details (order_number, repetitions, sets_number, week_day, rest_seconds, weight_value, notes_text, routine_id, exercise_id)
SELECT 1, 12, 4, 'TUESDAY', 90, NULL, 'Controlar la bajada', r.id, e.id
FROM routines r, exercises e WHERE r.routine_name = 'Piernas Poderosas' AND e.exercise_name = 'Sentadilla';

INSERT IGNORE INTO routine_details (order_number, repetitions, sets_number, week_day, rest_seconds, weight_value, notes_text, routine_id, exercise_id)
SELECT 2, 10, 4, 'TUESDAY', 90, NULL, 'Mantener espalda recta', r.id, e.id
FROM routines r, exercises e WHERE r.routine_name = 'Piernas Poderosas' AND e.exercise_name = 'Peso Muerto';

INSERT IGNORE INTO routine_details (order_number, repetitions, sets_number, week_day, rest_seconds, weight_value, notes_text, routine_id, exercise_id)
SELECT 3, 12, 3, 'TUESDAY', 60, NULL, 'Profundidad controlada', r.id, e.id
FROM routines r, exercises e WHERE r.routine_name = 'Piernas Poderosas' AND e.exercise_name = 'Sentadilla Búlgara';

INSERT IGNORE INTO routine_details (order_number, repetitions, sets_number, week_day, rest_seconds, weight_value, notes_text, routine_id, exercise_id)
SELECT 4, 15, 3, 'TUESDAY', 60, NULL, 'Peso moderado', r.id, e.id
FROM routines r, exercises e WHERE r.routine_name = 'Piernas Poderosas' AND e.exercise_name = 'Prensa de Piernas';

-- Detalles rutina Espalda y Bíceps
INSERT IGNORE INTO routine_details (order_number, repetitions, sets_number, week_day, rest_seconds, weight_value, notes_text, routine_id, exercise_id)
SELECT 1, 10, 4, 'THURSDAY', 90, NULL, 'Hasta la barbilla', r.id, e.id
FROM routines r, exercises e WHERE r.routine_name = 'Espalda y Bíceps' AND e.exercise_name = 'Dominadas';

INSERT IGNORE INTO routine_details (order_number, repetitions, sets_number, week_day, rest_seconds, weight_value, notes_text, routine_id, exercise_id)
SELECT 2, 12, 4, 'THURSDAY', 90, NULL, 'Tirar hacia el abdomen', r.id, e.id
FROM routines r, exercises e WHERE r.routine_name = 'Espalda y Bíceps' AND e.exercise_name = 'Remo con Barra';

INSERT IGNORE INTO routine_details (order_number, repetitions, sets_number, week_day, rest_seconds, weight_value, notes_text, routine_id, exercise_id)
SELECT 3, 12, 3, 'THURSDAY', 60, NULL, 'Control en la bajada', r.id, e.id
FROM routines r, exercises e WHERE r.routine_name = 'Espalda y Bíceps' AND e.exercise_name = 'Curl de Bíceps';

-- Detalles rutina HIIT
INSERT IGNORE INTO routine_details (order_number, repetitions, sets_number, week_day, rest_seconds, weight_value, notes_text, routine_id, exercise_id)
SELECT 1, 20, 4, 'FRIDAY', 30, NULL, 'Máxima velocidad', r.id, e.id
FROM routines r, exercises e WHERE r.routine_name = 'HIIT Avanzado' AND e.exercise_name = 'Burpees';

INSERT IGNORE INTO routine_details (order_number, repetitions, sets_number, week_day, rest_seconds, weight_value, notes_text, routine_id, exercise_id)
SELECT 2, 30, 4, 'FRIDAY', 30, NULL, 'Cadencia alta', r.id, e.id
FROM routines r, exercises e WHERE r.routine_name = 'HIIT Avanzado' AND e.exercise_name = 'Carrera Continua';

INSERT IGNORE INTO routine_details (order_number, repetitions, sets_number, week_day, rest_seconds, weight_value, notes_text, routine_id, exercise_id)
SELECT 3, 20, 4, 'FRIDAY', 30, NULL, 'Explosividad', r.id, e.id
FROM routines r, exercises e WHERE r.routine_name = 'HIIT Avanzado' AND e.exercise_name = 'Ciclismo Estático';

-- ============================================
-- 9. ASIGNACIONES DE ENTRENADORES
-- ============================================
INSERT IGNORE INTO trainer_assignments (assignment_date, end_date, is_active, notes_text, trainer_user_id, user_id)
SELECT NOW(), NULL, 1, 'Asignación inicial',
    (SELECT id FROM users WHERE email = 'entrenador@icesi.edu.co'),
    u.id
FROM users u WHERE u.email IN ('estudiante@icesi.edu.co', 'empleado@icesi.edu.co', 'pedro@icesi.edu.co', 'andres@icesi.edu.co', 'sofia@icesi.edu.co');

-- ============================================
-- 10. EVENTOS DE EJEMPLO
-- ============================================
INSERT IGNORE INTO events (event_name, event_desc, event_type, event_date, duration_minutes, max_capacity, current_enrolled, event_status, requires_registration, creation_date, image_url, price_amount, created_by_user_id, space_id)
SELECT 'Clase de Yoga', 'Clase de yoga para todos los niveles', 'CLASS',
    DATE_ADD(NOW(), INTERVAL 2 DAY), 60, 20, 0, 'SCHEDULED', 1,
    NOW(), '/images/yoga.jpg', 0,
    (SELECT id FROM users WHERE email = 'admin@icesi.edu.co'), s.id
FROM spaces s WHERE s.space_name = 'Salón de Yoga';

INSERT IGNORE INTO events (event_name, event_desc, event_type, event_date, duration_minutes, max_capacity, current_enrolled, event_status, requires_registration, creation_date, image_url, price_amount, created_by_user_id, space_id)
SELECT 'Torneo de Baloncesto', 'Torneo interuniversitario', 'TOURNAMENT',
    DATE_ADD(NOW(), INTERVAL 5 DAY), 240, 50, 0, 'SCHEDULED', 1,
    NOW(), '/images/basketball.jpg', 0,
    (SELECT id FROM users WHERE email = 'admin@icesi.edu.co'), s.id
FROM spaces s WHERE s.space_name = 'Cancha Múltiple';

INSERT IGNORE INTO events (event_name, event_desc, event_type, event_date, duration_minutes, max_capacity, current_enrolled, event_status, requires_registration, creation_date, image_url, price_amount, created_by_user_id, space_id)
SELECT 'Taller de Nutrición', 'Consejos para alimentación saludable', 'WORKSHOP',
    DATE_ADD(NOW(), INTERVAL 3 DAY), 90, 30, 0, 'SCHEDULED', 1,
    NOW(), '/images/nutrition.jpg', 0,
    (SELECT id FROM users WHERE email = 'admin@icesi.edu.co'), NULL;

INSERT IGNORE INTO events (event_name, event_desc, event_type, event_date, duration_minutes, max_capacity, current_enrolled, event_status, requires_registration, creation_date, image_url, price_amount, created_by_user_id, space_id)
SELECT 'Zumba en el Campus', 'Clase de zumba al aire libre', 'CLASS',
    DATE_ADD(NOW(), INTERVAL 10 DAY), 60, 40, 5, 'SCHEDULED', 1,
    NOW(), '/images/zumba.jpg', 0,
    (SELECT id FROM users WHERE email = 'admin@icesi.edu.co'), s.id
FROM spaces s WHERE s.space_name = 'Cancha Múltiple';

INSERT IGNORE INTO events (event_name, event_desc, event_type, event_date, duration_minutes, max_capacity, current_enrolled, event_status, requires_registration, creation_date, image_url, price_amount, created_by_user_id, space_id)
SELECT 'Torneo de Natación Interfacultades', 'Competencia de natación', 'TOURNAMENT',
    DATE_ADD(NOW(), INTERVAL 15 DAY), 180, 50, 8, 'SCHEDULED', 1,
    NOW(), '/images/swimming.jpg', 0,
    (SELECT id FROM users WHERE email = 'admin@icesi.edu.co'), s.id
FROM spaces s WHERE s.space_name = 'Piscina';

INSERT IGNORE INTO events (event_name, event_desc, event_type, event_date, duration_minutes, max_capacity, current_enrolled, event_status, requires_registration, creation_date, image_url, price_amount, created_by_user_id, space_id)
SELECT 'Maratón de Ciclismo', 'Recorrido de 50km alrededor de la ciudad', 'TOURNAMENT',
    DATE_ADD(NOW(), INTERVAL 20 DAY), 240, 100, 25, 'SCHEDULED', 1,
    NOW(), '/images/cycling_race.jpg', 50000,
    (SELECT id FROM users WHERE email = 'admin@icesi.edu.co'), NULL;

-- ============================================
-- 11. INSCRIPCIONES A EVENTOS
-- ============================================
INSERT IGNORE INTO event_registrations (registration_date, attended_flag, notification_sent, cancelled_flag, event_id, user_id)
SELECT NOW(), NULL, 1, 0, e.id, u.id
FROM events e, users u
WHERE e.event_name = 'Clase de Yoga' AND u.email IN ('estudiante@icesi.edu.co', 'empleado@icesi.edu.co');

INSERT IGNORE INTO event_registrations (registration_date, attended_flag, notification_sent, cancelled_flag, event_id, user_id)
SELECT NOW(), NULL, 1, 0, e.id, u.id
FROM events e, users u
WHERE e.event_name = 'Zumba en el Campus' AND u.email IN ('estudiante@icesi.edu.co', 'empleado@icesi.edu.co', 'pedro@icesi.edu.co', 'laura@icesi.edu.co', 'sofia@icesi.edu.co');

INSERT IGNORE INTO event_registrations (registration_date, attended_flag, notification_sent, cancelled_flag, event_id, user_id)
SELECT NOW(), NULL, 1, 0, e.id, u.id
FROM events e, users u
WHERE e.event_name = 'Torneo de Natación Interfacultades' AND u.email IN ('andres@icesi.edu.co', 'pedro@icesi.edu.co');

-- ============================================
-- 12. NOTIFICACIONES DE EJEMPLO
-- ============================================
INSERT IGNORE INTO notifications (notification_type, notification_title, notification_content, send_date, read_flag, priority_level, recipient_user_id, sender_user_id)
SELECT 'SYSTEM', 'Bienvenido', '¡Bienvenido a la plataforma de actividad física!', NOW(), 0, 'MEDIUM', u.id, NULL
FROM users u WHERE u.email IN ('estudiante@icesi.edu.co', 'empleado@icesi.edu.co');

INSERT IGNORE INTO notifications (notification_type, notification_title, notification_content, send_date, read_flag, priority_level, recipient_user_id, sender_user_id)
SELECT 'EVENT', 'Nuevo Evento: Yoga', 'Se ha abierto una nueva clase de yoga', NOW(), 0, 'HIGH', u.id, NULL
FROM users u WHERE u.email IN ('estudiante@icesi.edu.co', 'empleado@icesi.edu.co');

INSERT IGNORE INTO notifications (notification_type, notification_title, notification_content, send_date, read_flag, priority_level, recipient_user_id, sender_user_id)
SELECT 'EVENT', 'Nuevo Evento: Zumba', '¡Se ha abierto una clase de Zumba al aire libre!', NOW(), 0, 'HIGH', u.id, NULL
FROM users u WHERE u.email IN ('estudiante@icesi.edu.co', 'empleado@icesi.edu.co', 'pedro@icesi.edu.co', 'laura@icesi.edu.co', 'andres@icesi.edu.co', 'sofia@icesi.edu.co');

INSERT IGNORE INTO notifications (notification_type, notification_title, notification_content, send_date, read_flag, priority_level, recipient_user_id, sender_user_id)
SELECT 'REMINDER', 'Recordatorio: Clase de Yoga mañana', 'No olvides tu colchoneta para la clase de yoga',
    DATE_ADD(NOW(), INTERVAL 1 DAY), 0, 'MEDIUM', u.id, NULL
FROM users u WHERE u.email IN ('estudiante@icesi.edu.co', 'empleado@icesi.edu.co');

-- ============================================
-- 13. MENSAJES DE EJEMPLO
-- ============================================
INSERT IGNORE INTO messages (message_content, send_date, read_flag, sender_user_id, receiver_user_id, parent_message_id)
SELECT 'Hola Juan, ¿cómo vas con tu rutina? Recuerda mantener la constancia.', NOW(), 0, t.id, e.id, NULL
FROM users t, users e WHERE t.email = 'entrenador@icesi.edu.co' AND e.email = 'estudiante@icesi.edu.co';

INSERT IGNORE INTO messages (message_content, send_date, read_flag, sender_user_id, receiver_user_id, parent_message_id)
SELECT 'Hola Maria, excelente progreso esta semana. Sigue así.', NOW(), 0, t.id, e.id, NULL
FROM users t, users e WHERE t.email = 'entrenador@icesi.edu.co' AND e.email = 'empleado@icesi.edu.co';

INSERT IGNORE INTO messages (message_content, send_date, read_flag, sender_user_id, receiver_user_id, parent_message_id)
SELECT 'Hola Pedro, ¿cómo te fue con tu primera rutina? Cualquier duda me avisas.',
    DATE_SUB(NOW(), INTERVAL 4 DAY), 0, t.id, e.id, NULL
FROM users t, users e WHERE t.email = 'entrenador@icesi.edu.co' AND e.email = 'pedro@icesi.edu.co';

INSERT IGNORE INTO messages (message_content, send_date, read_flag, sender_user_id, receiver_user_id, parent_message_id)
SELECT 'Hola Andrés, excelente progreso en sentadilla. La próxima semana podemos aumentar el peso.',
    DATE_SUB(NOW(), INTERVAL 2 DAY), 0, t.id, e.id, NULL
FROM users t, users e WHERE t.email = 'entrenador@icesi.edu.co' AND e.email = 'andres@icesi.edu.co';

INSERT IGNORE INTO messages (message_content, send_date, read_flag, sender_user_id, receiver_user_id, parent_message_id)
SELECT 'Hola entrenador, me fue muy bien, aunque las sentadillas me costaron un poco',
    DATE_SUB(NOW(), INTERVAL 3 DAY), 0, e.id, t.id, NULL
FROM users t, users e WHERE t.email = 'entrenador@icesi.edu.co' AND e.email = 'pedro@icesi.edu.co';

-- ============================================
-- 14. RECOMENDACIONES DE ENTRENADOR
-- ============================================
INSERT IGNORE INTO recommendations (recommendation_title, recommendation_date, recommendation_type, recommendation_content, read_flag, valid_until_date, trainer_user_id, user_id)
SELECT 'Aumentar intensidad', NOW(), 'TIP',
    'Te recomiendo aumentar el peso en press de banca la próxima semana',
    0, DATE_ADD(CURDATE(), INTERVAL 1 MONTH), t.id, e.id
FROM users t, users e WHERE t.email = 'entrenador@icesi.edu.co' AND e.email = 'estudiante@icesi.edu.co';

INSERT IGNORE INTO recommendations (recommendation_title, recommendation_date, recommendation_type, recommendation_content, read_flag, valid_until_date, trainer_user_id, user_id)
SELECT 'Incluir cardio', NOW(), 'TIP',
    'Sería bueno que agregues 20 minutos de cardio después de tus rutinas',
    0, DATE_ADD(CURDATE(), INTERVAL 1 MONTH), t.id, e.id
FROM users t, users e WHERE t.email = 'entrenador@icesi.edu.co' AND e.email = 'empleado@icesi.edu.co';

INSERT IGNORE INTO recommendations (recommendation_title, recommendation_date, recommendation_type, recommendation_content, read_flag, valid_until_date, trainer_user_id, user_id)
SELECT 'Rutina recomendada', NOW(), 'ROUTINE',
    'Te recomiendo probar la rutina "Full Body Principiantes" para empezar',
    0, DATE_ADD(CURDATE(), INTERVAL 1 MONTH), t.id, u.id
FROM users t, users u
WHERE t.email = 'entrenador@icesi.edu.co' AND u.email IN ('pedro@icesi.edu.co', 'andres@icesi.edu.co');

INSERT IGNORE INTO recommendations (recommendation_title, recommendation_date, recommendation_type, recommendation_content, read_flag, valid_until_date, trainer_user_id, user_id)
SELECT 'Hidratación', NOW(), 'TIP',
    'Recuerda tomar al menos 2 litros de agua al día durante tus entrenamientos',
    0, DATE_ADD(CURDATE(), INTERVAL 1 MONTH), t.id, u.id
FROM users t, users u WHERE t.email = 'entrenador@icesi.edu.co' AND u.email = 'sofia@icesi.edu.co';

-- ============================================
-- 15. REPORTES DE EJEMPLO
-- ============================================
INSERT IGNORE INTO reports (generation_date, report_type, report_format, start_date, end_date, report_title, file_url, include_charts, user_id, generated_by_user_id)
SELECT NOW(), 'WEEKLY', 'PDF',
    DATE_SUB(CURDATE(), INTERVAL 7 DAY), CURDATE(),
    'Reporte Semanal - Estudiante', '/reports/student_weekly.pdf', 1, u.id, u.id
FROM users u WHERE u.email = 'estudiante@icesi.edu.co';

INSERT IGNORE INTO reports (generation_date, report_type, report_format, start_date, end_date, report_title, file_url, include_charts, user_id, generated_by_user_id)
SELECT NOW(), 'WEEKLY', 'PDF',
    DATE_SUB(CURDATE(), INTERVAL 7 DAY), CURDATE(),
    'Reporte Semanal - Empleado', '/reports/employee_weekly.pdf', 1, u.id, u.id
FROM users u WHERE u.email = 'empleado@icesi.edu.co';

INSERT IGNORE INTO reports (generation_date, report_type, report_format, start_date, end_date, report_title, file_url, include_charts, user_id, generated_by_user_id)
SELECT NOW(), 'MONTHLY', 'PDF',
    DATE_SUB(CURDATE(), INTERVAL 1 MONTH), CURDATE(),
    'Reporte Mensual - Pedro Martínez', '/reports/pedro_monthly.pdf', 1, u.id, u.id
FROM users u WHERE u.email = 'pedro@icesi.edu.co';

INSERT IGNORE INTO reports (generation_date, report_type, report_format, start_date, end_date, report_title, file_url, include_charts, user_id, generated_by_user_id)
SELECT NOW(), 'PROGRESS', 'PDF',
    DATE_SUB(CURDATE(), INTERVAL 2 WEEK), CURDATE(),
    'Reporte de Progreso - Estudiantes Asignados', '/reports/trainer_progress.pdf', 1, u.id, u.id
FROM users u WHERE u.email = 'entrenador@icesi.edu.co';

-- ============================================
-- 16. SESIONES DE ENTRENAMIENTO Y PROGRESO
-- ============================================
INSERT IGNORE INTO workout_sessions (session_date, start_time, end_time, notes_text, user_id, routine_id)
SELECT CURDATE(), DATE_SUB(NOW(), INTERVAL 2 HOUR), NOW(), 'Buena sesión', u.id, r.id
FROM users u, routines r WHERE u.email = 'estudiante@icesi.edu.co' AND r.routine_name = 'Full Body Principiantes';

INSERT IGNORE INTO workout_sessions (session_date, start_time, end_time, notes_text, user_id, routine_id)
SELECT DATE_SUB(CURDATE(), INTERVAL 5 DAY), DATE_SUB(NOW(), INTERVAL 3 HOUR), DATE_SUB(NOW(), INTERVAL 1 HOUR), 'Primera sesión', u.id, r.id
FROM users u, routines r WHERE u.email = 'pedro@icesi.edu.co' AND r.routine_name = 'Full Body Principiantes';

INSERT IGNORE INTO workout_sessions (session_date, start_time, end_time, notes_text, user_id, routine_id)
SELECT DATE_SUB(CURDATE(), INTERVAL 3 DAY), DATE_SUB(NOW(), INTERVAL 2 HOUR), NOW(), 'Excelente rendimiento', u.id, r.id
FROM users u, routines r WHERE u.email = 'andres@icesi.edu.co' AND r.routine_name = 'Piernas Poderosas';

INSERT IGNORE INTO workout_sessions (session_date, start_time, end_time, notes_text, user_id, routine_id)
SELECT DATE_SUB(CURDATE(), INTERVAL 2 DAY), DATE_SUB(NOW(), INTERVAL 1 HOUR), NOW(), 'Intensidad máxima', u.id, r.id
FROM users u, routines r WHERE u.email = 'sofia@icesi.edu.co' AND r.routine_name = 'HIIT Avanzado';

-- Progreso sesión estudiante
INSERT IGNORE INTO progress (completed_sets, completed_reps, completed_time, weight_used, effort_level, notes_text, is_completed, heart_rate, distance_value, user_id, exercise_id, workout_session_id)
SELECT 3, 12, NULL, 50.0, 7, 'Bien ejecutado', 1, 140, NULL, u.id, e.id, ws.id
FROM users u, exercises e, workout_sessions ws
WHERE u.email = 'estudiante@icesi.edu.co' AND e.exercise_name = 'Press de Banca'
  AND ws.session_date = CURDATE() AND ws.user_id = u.id;

INSERT IGNORE INTO progress (completed_sets, completed_reps, completed_time, weight_used, effort_level, notes_text, is_completed, heart_rate, distance_value, user_id, exercise_id, workout_session_id)
SELECT 3, 15, NULL, 60.0, 8, 'Piernas fuertes', 1, 145, NULL, u.id, e.id, ws.id
FROM users u, exercises e, workout_sessions ws
WHERE u.email = 'estudiante@icesi.edu.co' AND e.exercise_name = 'Sentadilla'
  AND ws.session_date = CURDATE() AND ws.user_id = u.id;

-- Progreso sesión Pedro
INSERT IGNORE INTO progress (completed_sets, completed_reps, completed_time, weight_used, effort_level, notes_text, is_completed, heart_rate, distance_value, user_id, exercise_id, workout_session_id)
SELECT 3, 12, NULL, 45.0, 6, 'Bien ejecutado', 1, 135, NULL, u.id, e.id, ws.id
FROM users u, exercises e, workout_sessions ws
WHERE u.email = 'pedro@icesi.edu.co' AND e.exercise_name = 'Press de Banca'
  AND ws.session_date = DATE_SUB(CURDATE(), INTERVAL 5 DAY) AND ws.user_id = u.id;

INSERT IGNORE INTO progress (completed_sets, completed_reps, completed_time, weight_used, effort_level, notes_text, is_completed, heart_rate, distance_value, user_id, exercise_id, workout_session_id)
SELECT 3, 15, NULL, 55.0, 7, 'Piernas fuertes', 1, 140, NULL, u.id, e.id, ws.id
FROM users u, exercises e, workout_sessions ws
WHERE u.email = 'pedro@icesi.edu.co' AND e.exercise_name = 'Sentadilla'
  AND ws.session_date = DATE_SUB(CURDATE(), INTERVAL 5 DAY) AND ws.user_id = u.id;

-- Progreso sesión Andrés
INSERT IGNORE INTO progress (completed_sets, completed_reps, completed_time, weight_used, effort_level, notes_text, is_completed, heart_rate, distance_value, user_id, exercise_id, workout_session_id)
SELECT 4, 12, NULL, 80.0, 8, 'Excelente técnica', 1, 150, NULL, u.id, e.id, ws.id
FROM users u, exercises e, workout_sessions ws
WHERE u.email = 'andres@icesi.edu.co' AND e.exercise_name = 'Sentadilla'
  AND ws.session_date = DATE_SUB(CURDATE(), INTERVAL 3 DAY) AND ws.user_id = u.id;

INSERT IGNORE INTO progress (completed_sets, completed_reps, completed_time, weight_used, effort_level, notes_text, is_completed, heart_rate, distance_value, user_id, exercise_id, workout_session_id)
SELECT 3, 12, NULL, 60.0, 7, 'Buen control', 1, 145, NULL, u.id, e.id, ws.id
FROM users u, exercises e, workout_sessions ws
WHERE u.email = 'andres@icesi.edu.co' AND e.exercise_name = 'Prensa de Piernas'
  AND ws.session_date = DATE_SUB(CURDATE(), INTERVAL 3 DAY) AND ws.user_id = u.id;

-- Progreso sesión Sofía
INSERT IGNORE INTO progress (completed_sets, completed_reps, completed_time, weight_used, effort_level, notes_text, is_completed, heart_rate, distance_value, user_id, exercise_id, workout_session_id)
SELECT 4, 20, NULL, NULL, 9, 'Alta intensidad', 1, 165, NULL, u.id, e.id, ws.id
FROM users u, exercises e, workout_sessions ws
WHERE u.email = 'sofia@icesi.edu.co' AND e.exercise_name = 'Burpees'
  AND ws.session_date = DATE_SUB(CURDATE(), INTERVAL 2 DAY) AND ws.user_id = u.id;

COMMIT;
