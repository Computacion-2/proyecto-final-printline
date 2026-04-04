-- ============================================
-- 1. PERMISOS DE LA APP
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
-- En produccion se usara BCrypt para passwords
-- Password para todos: "password123"
INSERT INTO users (email, password_hash, name, registration_date, active) VALUES
                                                                              ('estudiante@icesi.edu.co', '$2a$12$LE5wWF2zJKLfE98E4KgJPO.buVfS0xHlSg2F2ciQMnk5kdgEBx506', 'Juan Estudiante', CURRENT_TIMESTAMP(), 1),
                                                                              ('empleado@icesi.edu.co', '$2a$12$LE5wWF2zJKLfE98E4KgJPO.buVfS0xHlSg2F2ciQMnk5kdgEBx506', 'Maria Empleada', CURRENT_TIMESTAMP(), 1),
                                                                              ('entrenador@icesi.edu.co', '$2a$12$LE5wWF2zJKLfE98E4KgJPO.buVfS0xHlSg2F2ciQMnk5kdgEBx506', 'Carlos Entrenador', CURRENT_TIMESTAMP(), 1),
                                                                              ('admin@icesi.edu.co', '$2a$12$LE5wWF2zJKLfE98E4KgJPO.buVfS0xHlSg2F2ciQMnk5kdgEBx506', 'Ana Administradora', CURRENT_TIMESTAMP(), 1);
INSERT INTO users (email, password_hash, name, registration_date, active) VALUES
                                                                              ('pedro@icesi.edu.co', '$2a$12$LE5wWF2zJKLfE98E4KgJPO.buVfS0xHlSg2F2ciQMnk5kdgEBx506', 'Pedro Martínez', CURRENT_TIMESTAMP(), 1),
                                                                              ('laura@icesi.edu.co', '$2a$12$LE5wWF2zJKLfE98E4KgJPO.buVfS0xHlSg2F2ciQMnk5kdgEBx506', 'Laura Gómez', CURRENT_TIMESTAMP(), 1),
                                                                              ('andres@icesi.edu.co', '$2a$12$LE5wWF2zJKLfE98E4KgJPO.buVfS0xHlSg2F2ciQMnk5kdgEBx506', 'Andrés Rodríguez', CURRENT_TIMESTAMP(), 1),
                                                                              ('sofia@icesi.edu.co', '$2a$12$LE5wWF2zJKLfE98E4KgJPO.buVfS0xHlSg2F2ciQMnk5kdgEBx506', 'Sofía Fernández', CURRENT_TIMESTAMP(), 1);


-- ============================================
-- 5. ASIGNACION DE ROLES A USUARIOS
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

-- Asignar roles a nuevos usuarios
-- Pedro como ESTUDIANTE
INSERT INTO user_roles (user_id, role_id, assigned_date, is_active)
SELECT u.id, r.id, CURRENT_TIMESTAMP(), 1
FROM users u, roles r
WHERE u.email = 'pedro@icesi.edu.co' AND r.name = 'STUDENT';

-- Laura como EMPLOYEE
INSERT INTO user_roles (user_id, role_id, assigned_date, is_active)
SELECT u.id, r.id, CURRENT_TIMESTAMP(), 1
FROM users u, roles r
WHERE u.email = 'laura@icesi.edu.co' AND r.name = 'EMPLOYEE';

-- Andrés como ESTUDIANTE
INSERT INTO user_roles (user_id, role_id, assigned_date, is_active)
SELECT u.id, r.id, CURRENT_TIMESTAMP(), 1
FROM users u, roles r
WHERE u.email = 'andres@icesi.edu.co' AND r.name = 'STUDENT';

-- Sofía como ESTUDIANTE
INSERT INTO user_roles (user_id, role_id, assigned_date, is_active)
SELECT u.id, r.id, CURRENT_TIMESTAMP(), 1
FROM users u, roles r
WHERE u.email = 'sofia@icesi.edu.co' AND r.name = 'STUDENT';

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
-- Admin tiene ID 4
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
INSERT INTO exercises (exercise_name, exercise_type, exercise_desc, estimated_duration, difficulty_level, video_url, image_url, is_active, is_predefined, created_by_user_id) VALUES
                                                                                                                                                                                  ('Curl de Bíceps', 'STRENGTH', 'Ejercicio para brazos con mancuernas', 30, 'LOW', 'https://youtu.be/bicepcurl', '/images/bicepcurl.jpg', 1, 1, 4),
                                                                                                                                                                                  ('Extensión de Tríceps', 'STRENGTH', 'Ejercicio para tríceps con polea', 30, 'MEDIUM', 'https://youtu.be/tricep', '/images/tricep.jpg', 1, 1, 4),
                                                                                                                                                                                  ('Remo con Barra', 'STRENGTH', 'Ejercicio para espalda', 45, 'MEDIUM', 'https://youtu.be/row', '/images/row.jpg', 1, 1, 4),
                                                                                                                                                                                  ('Prensa de Piernas', 'STRENGTH', 'Ejercicio para piernas en máquina', 40, 'MEDIUM', 'https://youtu.be/legpress', '/images/legpress.jpg', 1, 1, 4),
                                                                                                                                                                                  ('Elevaciones Laterales', 'STRENGTH', 'Ejercicio para hombros', 25, 'LOW', 'https://youtu.be/lateralraise', '/images/lateralraise.jpg', 1, 1, 4),
                                                                                                                                                                                  ('Caminata en Cinta', 'CARDIO', 'Caminata a ritmo moderado', 45, 'LOW', 'https://youtu.be/treadmill', '/images/treadmill.jpg', 1, 1, 4),
                                                                                                                                                                                  ('Ciclismo Estático', 'CARDIO', 'Bicicleta fija', 40, 'MEDIUM', 'https://youtu.be/cycling', '/images/cycling.jpg', 1, 1, 4),
                                                                                                                                                                                  ('Elíptica', 'CARDIO', 'Máquina elíptica', 35, 'MEDIUM', 'https://youtu.be/elliptical', '/images/elliptical.jpg', 1, 1, 4),
                                                                                                                                                                                  ('Yoga - Guerrero', 'MOBILITY', 'Postura de guerrero para fuerza y equilibrio', 25, 'MEDIUM', 'https://youtu.be/warrior', '/images/warrior.jpg', 1, 1, 4),
                                                                                                                                                                                  ('Yoga - Perro boca abajo', 'MOBILITY', 'Postura de estiramiento completo', 15, 'LOW', 'https://youtu.be/downdog', '/images/downdog.jpg', 1, 1, 4),
                                                                                                                                                                                  ('Sentadilla Búlgara', 'STRENGTH', 'Sentadilla unilateral', 30, 'HIGH', 'https://youtu.be/bulgariansquat', '/images/bulgariansquat.jpg', 1, 1, 4),
                                                                                                                                                                                  ('Peso Muerto Rumano', 'STRENGTH', 'Variante de peso muerto', 45, 'HIGH', 'https://youtu.be/rdl', '/images/rdl.jpg', 1, 1, 4);
-- ============================================
-- 8. RUTINAS PREDISEÑADAS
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

-- Rutina 3: Piernas (creada por entrenador ID 3)
INSERT INTO routines (routine_name, routine_desc, is_template, creation_date, start_date, end_date, is_active, weekly_frequency, owner_user_id, created_by_user_id) VALUES
    ('Piernas Poderosas', 'Rutina enfocada en piernas y glúteos', 1, CURRENT_TIMESTAMP(), CURRENT_DATE(), DATEADD('MONTH', 1, CURRENT_DATE()), 1, 2, 3, 3);

-- Detalles de la rutina Piernas
INSERT INTO routine_details (order_number, repetitions, sets_number, week_day, rest_seconds, weight_value, notes_text, routine_id, exercise_id)
SELECT 1, 12, 4, 'TUESDAY', 90, NULL, 'Controlar la bajada', r.id, e.id
FROM routines r, exercises e
WHERE r.routine_name = 'Piernas Poderosas' AND e.exercise_name = 'Sentadilla';

INSERT INTO routine_details (order_number, repetitions, sets_number, week_day, rest_seconds, weight_value, notes_text, routine_id, exercise_id)
SELECT 2, 10, 4, 'TUESDAY', 90, NULL, 'Mantener espalda recta', r.id, e.id
FROM routines r, exercises e
WHERE r.routine_name = 'Piernas Poderosas' AND e.exercise_name = 'Peso Muerto';

INSERT INTO routine_details (order_number, repetitions, sets_number, week_day, rest_seconds, weight_value, notes_text, routine_id, exercise_id)
SELECT 3, 12, 3, 'TUESDAY', 60, NULL, 'Profundidad controlada', r.id, e.id
FROM routines r, exercises e
WHERE r.routine_name = 'Piernas Poderosas' AND e.exercise_name = 'Sentadilla Búlgara';

INSERT INTO routine_details (order_number, repetitions, sets_number, week_day, rest_seconds, weight_value, notes_text, routine_id, exercise_id)
SELECT 4, 15, 3, 'TUESDAY', 60, NULL, 'Peso moderado', r.id, e.id
FROM routines r, exercises e
WHERE r.routine_name = 'Piernas Poderosas' AND e.exercise_name = 'Prensa de Piernas';

-- Rutina 4: Espalda y Bíceps (creada por entrenador ID 3)
INSERT INTO routines (routine_name, routine_desc, is_template, creation_date, start_date, end_date, is_active, weekly_frequency, owner_user_id, created_by_user_id) VALUES
    ('Espalda y Bíceps', 'Rutina de tracción', 1, CURRENT_TIMESTAMP(), CURRENT_DATE(), DATEADD('MONTH', 1, CURRENT_DATE()), 1, 2, 3, 3);

-- Detalles de la rutina Espalda y Bíceps
INSERT INTO routine_details (order_number, repetitions, sets_number, week_day, rest_seconds, weight_value, notes_text, routine_id, exercise_id)
SELECT 1, 10, 4, 'THURSDAY', 90, NULL, 'Hasta la barbilla', r.id, e.id
FROM routines r, exercises e
WHERE r.routine_name = 'Espalda y Bíceps' AND e.exercise_name = 'Dominadas';

INSERT INTO routine_details (order_number, repetitions, sets_number, week_day, rest_seconds, weight_value, notes_text, routine_id, exercise_id)
SELECT 2, 12, 4, 'THURSDAY', 90, NULL, 'Tirar hacia el abdomen', r.id, e.id
FROM routines r, exercises e
WHERE r.routine_name = 'Espalda y Bíceps' AND e.exercise_name = 'Remo con Barra';

INSERT INTO routine_details (order_number, repetitions, sets_number, week_day, rest_seconds, weight_value, notes_text, routine_id, exercise_id)
SELECT 3, 12, 3, 'THURSDAY', 60, NULL, 'Control en la bajada', r.id, e.id
FROM routines r, exercises e
WHERE r.routine_name = 'Espalda y Bíceps' AND e.exercise_name = 'Curl de Bíceps';

-- Rutina 5: Cardio HIIT (creada por entrenador ID 3)
INSERT INTO routines (routine_name, routine_desc, is_template, creation_date, start_date, end_date, is_active, weekly_frequency, owner_user_id, created_by_user_id) VALUES
    ('HIIT Avanzado', 'Entrenamiento intervalado de alta intensidad', 1, CURRENT_TIMESTAMP(), CURRENT_DATE(), DATEADD('MONTH', 1, CURRENT_DATE()), 1, 3, 3, 3);

-- Detalles de la rutina HIIT
INSERT INTO routine_details (order_number, repetitions, sets_number, week_day, rest_seconds, weight_value, notes_text, routine_id, exercise_id)
SELECT 1, 20, 4, 'FRIDAY', 30, NULL, 'Máxima velocidad', r.id, e.id
FROM routines r, exercises e
WHERE r.routine_name = 'HIIT Avanzado' AND e.exercise_name = 'Burpees';

INSERT INTO routine_details (order_number, repetitions, sets_number, week_day, rest_seconds, weight_value, notes_text, routine_id, exercise_id)
SELECT 2, 30, 4, 'FRIDAY', 30, NULL, 'Cadencia alta', r.id, e.id
FROM routines r, exercises e
WHERE r.routine_name = 'HIIT Avanzado' AND e.exercise_name = 'Carrera Continua';

INSERT INTO routine_details (order_number, repetitions, sets_number, week_day, rest_seconds, weight_value, notes_text, routine_id, exercise_id)
SELECT 3, 20, 4, 'FRIDAY', 30, NULL, 'Explosividad', r.id, e.id
FROM routines r, exercises e
WHERE r.routine_name = 'HIIT Avanzado' AND e.exercise_name = 'Ciclismo Estático';

-- ============================================
-- 9. ASIGNACIONES DE ENTRENADORES
-- ============================================
-- Asignar entrenador (ID 3) a estudiante (ID 1)
INSERT INTO trainer_assignments (assignment_date, end_date, is_active, notes_text, trainer_user_id, user_id) VALUES
    (CURRENT_TIMESTAMP(), NULL, 1, 'Asignación inicial', 3, 1);

-- Asignar entrenador (ID 3) a empleado (ID 2)
INSERT INTO trainer_assignments (assignment_date, end_date, is_active, notes_text, trainer_user_id, user_id) VALUES
    (CURRENT_TIMESTAMP(), NULL, 1, 'Asignación inicial', 3, 2);

INSERT INTO trainer_assignments (assignment_date, end_date, is_active, notes_text, trainer_user_id, user_id) VALUES
                                                                                                                 (CURRENT_TIMESTAMP(), NULL, 1, 'Seguimiento personalizado', 3, (SELECT id FROM users WHERE email = 'pedro@icesi.edu.co')),
                                                                                                                 (CURRENT_TIMESTAMP(), NULL, 1, 'Rutina de fuerza', 3, (SELECT id FROM users WHERE email = 'andres@icesi.edu.co')),
                                                                                                                 (CURRENT_TIMESTAMP(), NULL, 1, 'Enfoque en cardio', 3, (SELECT id FROM users WHERE email = 'sofia@icesi.edu.co'));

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

-- Evento: Clase de Zumba
INSERT INTO events (event_name, event_desc, event_type, event_date, duration_minutes, max_capacity, current_enrolled, event_status, requires_registration, creation_date, image_url, price_amount, created_by_user_id, space_id)
SELECT
    'Zumba en el Campus', 'Clase de zumba al aire libre', 'CLASS',
    TIMESTAMPADD('DAY', 10, CURRENT_TIMESTAMP()), 60, 40, 5, 'SCHEDULED', 1,
    CURRENT_TIMESTAMP(), '/images/zumba.jpg', 0, 4, s.id
FROM spaces s WHERE s.space_name = 'Cancha Múltiple';

-- Evento: Torneo de Natación
INSERT INTO events (event_name, event_desc, event_type, event_date, duration_minutes, max_capacity, current_enrolled, event_status, requires_registration, creation_date, image_url, price_amount, created_by_user_id, space_id)
SELECT
    'Torneo de Natación Interfacultades', 'Competencia de natación', 'TOURNAMENT',
    TIMESTAMPADD('DAY', 15, CURRENT_TIMESTAMP()), 180, 50, 8, 'SCHEDULED', 1,
    CURRENT_TIMESTAMP(), '/images/swimming.jpg', 0, 4, s.id
FROM spaces s WHERE s.space_name = 'Piscina';

-- Evento: Maratón de Ciclismo
INSERT INTO events (event_name, event_desc, event_type, event_date, duration_minutes, max_capacity, current_enrolled, event_status, requires_registration, creation_date, image_url, price_amount, created_by_user_id, space_id)
SELECT
    'Maratón de Ciclismo', 'Recorrido de 50km alrededor de la ciudad', 'TOURNAMENT',
    TIMESTAMPADD('DAY', 20, CURRENT_TIMESTAMP()), 240, 100, 25, 'SCHEDULED', 1,
    CURRENT_TIMESTAMP(), '/images/cycling_race.jpg', 50000, 4, NULL;

-- ============================================
-- 11. INSCRIPCIONES A EVENTOS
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

-- Inscripciones a Zumba
INSERT INTO event_registrations (registration_date, attended_flag, notification_sent, cancelled_flag, event_id, user_id)
SELECT CURRENT_TIMESTAMP(), NULL, 1, 0, e.id, u.id
FROM events e, users u
WHERE e.event_name = 'Zumba en el Campus' AND u.email IN ('estudiante@icesi.edu.co', 'empleado@icesi.edu.co', 'pedro@icesi.edu.co', 'laura@icesi.edu.co', 'sofia@icesi.edu.co');

-- Inscripciones a Torneo de Natación
INSERT INTO event_registrations (registration_date, attended_flag, notification_sent, cancelled_flag, event_id, user_id)
SELECT CURRENT_TIMESTAMP(), NULL, 1, 0, e.id, u.id
FROM events e, users u
WHERE e.event_name = 'Torneo de Natación Interfacultades' AND u.email IN ('andres@icesi.edu.co', 'pedro@icesi.edu.co');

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

-- Notificaciones de nuevos eventos
INSERT INTO notifications (notification_type, notification_title, notification_content, send_date, read_flag, priority_level, recipient_user_id, sender_user_id)
SELECT 'EVENT', 'Nuevo Evento: Zumba', '¡Se ha abierto una clase de Zumba al aire libre!', CURRENT_TIMESTAMP(), 0, 'HIGH', u.id, NULL
FROM users u WHERE u.email IN ('estudiante@icesi.edu.co', 'empleado@icesi.edu.co', 'pedro@icesi.edu.co', 'laura@icesi.edu.co', 'andres@icesi.edu.co', 'sofia@icesi.edu.co');

-- Notificaciones de recordatorio de eventos
INSERT INTO notifications (notification_type, notification_title, notification_content, send_date, read_flag, priority_level, recipient_user_id, sender_user_id)
SELECT 'REMINDER', 'Recordatorio: Clase de Yoga mañana', 'No olvides tu colchoneta para la clase de yoga', TIMESTAMPADD('DAY', 1, CURRENT_TIMESTAMP()), 0, 'MEDIUM', u.id, NULL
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

-- Mensajes de seguimiento
INSERT INTO messages (message_content, send_date, read_flag, sender_user_id, receiver_user_id, parent_message_id)
SELECT 'Hola Pedro, ¿cómo te fue con tu primera rutina? Cualquier duda me avisas.', CURRENT_TIMESTAMP() - 4, 0, t.id, e.id, NULL
FROM users t, users e
WHERE t.email = 'entrenador@icesi.edu.co' AND e.email = 'pedro@icesi.edu.co';

INSERT INTO messages (message_content, send_date, read_flag, sender_user_id, receiver_user_id, parent_message_id)
SELECT 'Hola Andrés, excelente progreso en sentadilla. La próxima semana podemos aumentar el peso.', CURRENT_TIMESTAMP() - 2, 0, t.id, e.id, NULL
FROM users t, users e
WHERE t.email = 'entrenador@icesi.edu.co' AND e.email = 'andres@icesi.edu.co';

-- Respuestas de estudiantes
INSERT INTO messages (message_content, send_date, read_flag, sender_user_id, receiver_user_id, parent_message_id)
SELECT 'Hola entrenador, me fue muy bien, aunque las sentadillas me costaron un poco', CURRENT_TIMESTAMP() - 3, 0, e.id, t.id, (SELECT id FROM messages WHERE message_content LIKE '%Pedro%' AND receiver_user_id = e.id)
FROM users t, users e
WHERE t.email = 'entrenador@icesi.edu.co' AND e.email = 'pedro@icesi.edu.co';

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

-- Recomendaciones para nuevos estudiantes
INSERT INTO recommendations (recommendation_title, recommendation_date, recommendation_type, recommendation_content, read_flag, valid_until_date, trainer_user_id, user_id)
SELECT 'Rutina recomendada', CURRENT_TIMESTAMP(), 'ROUTINE', 'Te recomiendo probar la rutina "Full Body Principiantes" para empezar', 0, DATEADD('MONTH', 1, CURRENT_DATE()), t.id, u.id
FROM users t, users u
WHERE t.email = 'entrenador@icesi.edu.co' AND u.email IN ('pedro@icesi.edu.co', 'andres@icesi.edu.co');

-- Recomendación nutricional
INSERT INTO recommendations (recommendation_title, recommendation_date, recommendation_type, recommendation_content, read_flag, valid_until_date, trainer_user_id, user_id)
SELECT 'Hidratación', CURRENT_TIMESTAMP(), 'TIP', 'Recuerda tomar al menos 2 litros de agua al día durante tus entrenamientos', 0, DATEADD('MONTH', 1, CURRENT_DATE()), t.id, u.id
FROM users t, users u
WHERE t.email = 'entrenador@icesi.edu.co' AND u.email = 'sofia@icesi.edu.co';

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

-- Reporte mensual para estudiante
INSERT INTO reports (generation_date, report_type, report_format, start_date, end_date, report_title, file_url, include_charts, user_id, generated_by_user_id)
SELECT CURRENT_TIMESTAMP(), 'MONTHLY', 'PDF', DATEADD('MONTH', -1, CURRENT_DATE()), CURRENT_DATE(), 'Reporte Mensual - Pedro Martínez', '/reports/pedro_monthly.pdf', 1, u.id, u.id
FROM users u WHERE u.email = 'pedro@icesi.edu.co';

-- Reporte de progreso para entrenador
INSERT INTO reports (generation_date, report_type, report_format, start_date, end_date, report_title, file_url, include_charts, user_id, generated_by_user_id)
SELECT CURRENT_TIMESTAMP(), 'PROGRESS', 'PDF', DATEADD('WEEK', -2, CURRENT_DATE()), CURRENT_DATE(), 'Reporte de Progreso - Estudiantes Asignados', '/reports/trainer_progress.pdf', 1, u.id, u.id
FROM users u WHERE u.email = 'entrenador@icesi.edu.co';

-- ============================================
-- 16. SESIONES DE ENTRENAMIENTO Y PROGRESO (EJEMPLO)
-- ============================================
-- Sesión para estudiante
INSERT INTO workout_sessions (session_date, start_time, end_time, notes_text, user_id, routine_id)
SELECT CURRENT_DATE(), TIMESTAMPADD('HOUR', -2, CURRENT_TIMESTAMP()), CURRENT_TIMESTAMP(), 'Buena sesión', u.id, r.id
FROM users u, routines r
WHERE u.email = 'estudiante@icesi.edu.co' AND r.routine_name = 'Full Body Principiantes';

-- Sesión para Pedro (estudiante) - Full Body
INSERT INTO workout_sessions (session_date, start_time, end_time, notes_text, user_id, routine_id)
SELECT CURRENT_DATE() - 5, TIMESTAMPADD('HOUR', -3, CURRENT_TIMESTAMP()) - 5, TIMESTAMPADD('HOUR', -1, CURRENT_TIMESTAMP()) - 5, 'Primera sesión', u.id, r.id
FROM users u, routines r
WHERE u.email = 'pedro@icesi.edu.co' AND r.routine_name = 'Full Body Principiantes';

-- Sesión para Andrés (estudiante) - Piernas
INSERT INTO workout_sessions (session_date, start_time, end_time, notes_text, user_id, routine_id)
SELECT CURRENT_DATE() - 3, TIMESTAMPADD('HOUR', -2, CURRENT_TIMESTAMP()) - 3, CURRENT_TIMESTAMP() - 3, 'Excelente rendimiento', u.id, r.id
FROM users u, routines r
WHERE u.email = 'andres@icesi.edu.co' AND r.routine_name = 'Piernas Poderosas';

-- Sesión para Sofía (estudiante) - Cardio HIIT
INSERT INTO workout_sessions (session_date, start_time, end_time, notes_text, user_id, routine_id)
SELECT CURRENT_DATE() - 2, TIMESTAMPADD('HOUR', -1, CURRENT_TIMESTAMP()) - 2, CURRENT_TIMESTAMP() - 2, 'Intensidad máxima', u.id, r.id
FROM users u, routines r
WHERE u.email = 'sofia@icesi.edu.co' AND r.routine_name = 'HIIT Avanzado';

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

-- Progreso para Pedro en sesión 1
INSERT INTO progress (completed_sets, completed_reps, completed_time, weight_used, effort_level, notes_text, is_completed, heart_rate, distance_value, user_id, exercise_id, workout_session_id)
SELECT 3, 12, NULL, 45.0, 6, 'Bien ejecutado', 1, 135, NULL, u.id, e.id, ws.id
FROM users u, exercises e, workout_sessions ws
WHERE u.email = 'pedro@icesi.edu.co'
  AND e.exercise_name = 'Press de Banca'
  AND ws.session_date = CURRENT_DATE() - 5
  AND ws.user_id = u.id;

INSERT INTO progress (completed_sets, completed_reps, completed_time, weight_used, effort_level, notes_text, is_completed, heart_rate, distance_value, user_id, exercise_id, workout_session_id)
SELECT 3, 15, NULL, 55.0, 7, 'Piernas fuertes', 1, 140, NULL, u.id, e.id, ws.id
FROM users u, exercises e, workout_sessions ws
WHERE u.email = 'pedro@icesi.edu.co'
  AND e.exercise_name = 'Sentadilla'
  AND ws.session_date = CURRENT_DATE() - 5
  AND ws.user_id = u.id;

-- Progreso para Andrés en sesión de piernas
INSERT INTO progress (completed_sets, completed_reps, completed_time, weight_used, effort_level, notes_text, is_completed, heart_rate, distance_value, user_id, exercise_id, workout_session_id)
SELECT 4, 12, NULL, 80.0, 8, 'Excelente técnica', 1, 150, NULL, u.id, e.id, ws.id
FROM users u, exercises e, workout_sessions ws
WHERE u.email = 'andres@icesi.edu.co'
  AND e.exercise_name = 'Sentadilla'
  AND ws.session_date = CURRENT_DATE() - 3
  AND ws.user_id = u.id;

INSERT INTO progress (completed_sets, completed_reps, completed_time, weight_used, effort_level, notes_text, is_completed, heart_rate, distance_value, user_id, exercise_id, workout_session_id)
SELECT 3, 12, NULL, 60.0, 7, 'Buen control', 1, 145, NULL, u.id, e.id, ws.id
FROM users u, exercises e, workout_sessions ws
WHERE u.email = 'andres@icesi.edu.co'
  AND e.exercise_name = 'Prensa de Piernas'
  AND ws.session_date = CURRENT_DATE() - 3
  AND ws.user_id = u.id;

-- Progreso para Sofía en sesión HIIT
INSERT INTO progress (completed_sets, completed_reps, completed_time, weight_used, effort_level, notes_text, is_completed, heart_rate, distance_value, user_id, exercise_id, workout_session_id)
SELECT 4, 20, NULL, NULL, 9, 'Alta intensidad', 1, 165, NULL, u.id, e.id, ws.id
FROM users u, exercises e, workout_sessions ws
WHERE u.email = 'sofia@icesi.edu.co'
  AND e.exercise_name = 'Burpees'
  AND ws.session_date = CURRENT_DATE() - 2
  AND ws.user_id = u.id;

COMMIT;