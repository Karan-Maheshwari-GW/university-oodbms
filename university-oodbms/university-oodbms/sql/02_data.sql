-- =====================================================================
-- Sample data. OIDs are fixed so the Postman requests work out of the box.
--   Teachers    aaaaaaaa-0000-0000-0000-00000000000N
--   Students    bbbbbbbb-0000-0000-0000-00000000000N
--   Courses     cccccccc-0000-0000-0000-00000000000N
--   Enrollments dddddddd-0000-0000-0000-0000000000NN
--   Results     eeeeeeee-0000-0000-0000-0000000000NN
-- Grade scale: >=85 A (4.00) | >=70 B (3.00) | >=55 C (2.00) | >=50 D (1.00) | else F (0.00)
-- =====================================================================
USE university_oodbms;

-- ---------------- Teachers ----------------
INSERT INTO person (oid, name, email, date_of_birth, street, city, country) VALUES
('aaaaaaaa-0000-0000-0000-000000000001', 'Dr. Sara Ahmed',       'sara.ahmed@uni.edu',       '1980-03-14', '12 University Road', 'Karachi', 'Pakistan'),
('aaaaaaaa-0000-0000-0000-000000000002', 'Dr. Imran Qureshi',    'imran.qureshi@uni.edu',    '1983-07-22', '45 Garden Town',     'Lahore',  'Pakistan'),
('aaaaaaaa-0000-0000-0000-000000000003', 'Prof. Ayesha Siddiqui','ayesha.siddiqui@uni.edu',  '1975-11-02', '8 Clifton Block 5',  'Karachi', 'Pakistan'),
('aaaaaaaa-0000-0000-0000-000000000004', 'Dr. Bilal Hussain',    'bilal.hussain@uni.edu',    '1985-01-30', '23 F-7 Markaz',      'Islamabad','Pakistan');

INSERT INTO teacher (oid, employee_no, department, designation) VALUES
('aaaaaaaa-0000-0000-0000-000000000001', 'EMP-1001', 'Computer Science', 'Professor'),
('aaaaaaaa-0000-0000-0000-000000000002', 'EMP-1002', 'Computer Science', 'Associate Professor'),
('aaaaaaaa-0000-0000-0000-000000000003', 'EMP-1003', 'Mathematics',      'Professor'),
('aaaaaaaa-0000-0000-0000-000000000004', 'EMP-1004', 'Computer Science', 'Assistant Professor');

INSERT INTO teacher_specialization (teacher_oid, specialization) VALUES
('aaaaaaaa-0000-0000-0000-000000000001', 'Databases'),
('aaaaaaaa-0000-0000-0000-000000000001', 'Data Mining'),
('aaaaaaaa-0000-0000-0000-000000000002', 'Software Engineering'),
('aaaaaaaa-0000-0000-0000-000000000002', 'Object-Oriented Programming'),
('aaaaaaaa-0000-0000-0000-000000000003', 'Linear Algebra'),
('aaaaaaaa-0000-0000-0000-000000000003', 'Statistics'),
('aaaaaaaa-0000-0000-0000-000000000004', 'Machine Learning'),
('aaaaaaaa-0000-0000-0000-000000000004', 'Artificial Intelligence');

-- ---------------- Students ----------------
-- Students 1 and 2 have the SAME name, major, year and birth date: two different objects, two different OIDs.
INSERT INTO person (oid, name, email, date_of_birth, street, city, country) VALUES
('bbbbbbbb-0000-0000-0000-000000000001', 'Ahmed Raza',  'ahmed.raza1@student.uni.edu', '2003-05-10', '5 Gulshan Block 2',  'Karachi',   'Pakistan'),
('bbbbbbbb-0000-0000-0000-000000000002', 'Ahmed Raza',  'ahmed.raza2@student.uni.edu', '2003-05-10', '77 Model Town',      'Lahore',    'Pakistan'),
('bbbbbbbb-0000-0000-0000-000000000003', 'Fatima Noor', 'fatima.noor@student.uni.edu', '2002-09-18', '19 DHA Phase 6',     'Karachi',   'Pakistan'),
('bbbbbbbb-0000-0000-0000-000000000004', 'Hamza Sheikh','hamza.sheikh@student.uni.edu','2004-02-25', '3 Blue Area',        'Islamabad', 'Pakistan'),
('bbbbbbbb-0000-0000-0000-000000000005', 'Zainab Malik','zainab.malik@student.uni.edu','1999-12-01', '61 Bahria Town',     'Rawalpindi','Pakistan'),
('bbbbbbbb-0000-0000-0000-000000000006', 'Usman Tariq', 'usman.tariq@student.uni.edu', '1998-06-15', '14 Johar Town',      'Lahore',    'Pakistan');

INSERT INTO student (oid, roll_no, enrollment_year) VALUES
('bbbbbbbb-0000-0000-0000-000000000001', 'UG-2023-001', 2023),
('bbbbbbbb-0000-0000-0000-000000000002', 'UG-2023-002', 2023),
('bbbbbbbb-0000-0000-0000-000000000003', 'UG-2022-014', 2022),
('bbbbbbbb-0000-0000-0000-000000000004', 'UG-2024-007', 2024),
('bbbbbbbb-0000-0000-0000-000000000005', 'PG-2024-003', 2024),
('bbbbbbbb-0000-0000-0000-000000000006', 'PG-2023-011', 2023);

INSERT INTO undergraduate_student (oid, major) VALUES
('bbbbbbbb-0000-0000-0000-000000000001', 'Computer Science'),
('bbbbbbbb-0000-0000-0000-000000000002', 'Computer Science'),
('bbbbbbbb-0000-0000-0000-000000000003', 'Software Engineering'),
('bbbbbbbb-0000-0000-0000-000000000004', 'Data Science');

INSERT INTO postgraduate_student (oid, thesis_title, supervisor_oid) VALUES
('bbbbbbbb-0000-0000-0000-000000000005', 'Graph-based Object Stores for Learning Analytics', 'aaaaaaaa-0000-0000-0000-000000000001'),
('bbbbbbbb-0000-0000-0000-000000000006', 'Schema Evolution in Object Databases',             'aaaaaaaa-0000-0000-0000-000000000004');

-- ---------------- Courses ----------------
-- CS301 has capacity 4 and four active enrollments, so it is FULL (good for the "course is full" demo).
INSERT INTO course (oid, code, title, credit_hours, capacity, teacher_oid, day_of_week, start_time, end_time, room) VALUES
('cccccccc-0000-0000-0000-000000000001', 'CS301', 'Advanced Database Design',      3,  4, 'aaaaaaaa-0000-0000-0000-000000000001', 'MONDAY',    '09:00:00', '10:30:00', 'A-101'),
('cccccccc-0000-0000-0000-000000000002', 'CS205', 'Object Oriented Programming',   4, 30, 'aaaaaaaa-0000-0000-0000-000000000002', 'TUESDAY',   '11:00:00', '12:30:00', 'B-204'),
('cccccccc-0000-0000-0000-000000000003', 'MA101', 'Calculus I',                    3, 40, 'aaaaaaaa-0000-0000-0000-000000000003', 'WEDNESDAY', '08:30:00', '10:00:00', 'C-012'),
('cccccccc-0000-0000-0000-000000000004', 'CS410', 'Machine Learning',              3, 25, 'aaaaaaaa-0000-0000-0000-000000000004', 'THURSDAY',  '14:00:00', '15:30:00', 'Lab-3'),
('cccccccc-0000-0000-0000-000000000005', 'CS302', 'Software Engineering',          3, 30, 'aaaaaaaa-0000-0000-0000-000000000002', 'FRIDAY',    '10:00:00', '11:30:00', 'B-110');

-- ---------------- Enrollments ----------------
INSERT INTO enrollment (oid, student_oid, course_oid, enrolled_on, status) VALUES
('dddddddd-0000-0000-0000-000000000001', 'bbbbbbbb-0000-0000-0000-000000000001', 'cccccccc-0000-0000-0000-000000000001', '2025-09-01', 'COMPLETED'),
('dddddddd-0000-0000-0000-000000000002', 'bbbbbbbb-0000-0000-0000-000000000001', 'cccccccc-0000-0000-0000-000000000002', '2025-09-01', 'COMPLETED'),
('dddddddd-0000-0000-0000-000000000003', 'bbbbbbbb-0000-0000-0000-000000000002', 'cccccccc-0000-0000-0000-000000000001', '2025-09-01', 'COMPLETED'),
('dddddddd-0000-0000-0000-000000000004', 'bbbbbbbb-0000-0000-0000-000000000002', 'cccccccc-0000-0000-0000-000000000003', '2025-09-02', 'COMPLETED'),
('dddddddd-0000-0000-0000-000000000005', 'bbbbbbbb-0000-0000-0000-000000000003', 'cccccccc-0000-0000-0000-000000000001', '2025-09-02', 'COMPLETED'),
('dddddddd-0000-0000-0000-000000000006', 'bbbbbbbb-0000-0000-0000-000000000003', 'cccccccc-0000-0000-0000-000000000005', '2025-09-02', 'COMPLETED'),
('dddddddd-0000-0000-0000-000000000007', 'bbbbbbbb-0000-0000-0000-000000000003', 'cccccccc-0000-0000-0000-000000000002', '2026-02-02', 'ENROLLED'),
('dddddddd-0000-0000-0000-000000000008', 'bbbbbbbb-0000-0000-0000-000000000004', 'cccccccc-0000-0000-0000-000000000003', '2025-09-03', 'COMPLETED'),
('dddddddd-0000-0000-0000-000000000009', 'bbbbbbbb-0000-0000-0000-000000000004', 'cccccccc-0000-0000-0000-000000000004', '2026-02-03', 'ENROLLED'),
('dddddddd-0000-0000-0000-000000000010', 'bbbbbbbb-0000-0000-0000-000000000005', 'cccccccc-0000-0000-0000-000000000001', '2025-09-01', 'COMPLETED'),
('dddddddd-0000-0000-0000-000000000011', 'bbbbbbbb-0000-0000-0000-000000000005', 'cccccccc-0000-0000-0000-000000000004', '2025-09-01', 'COMPLETED'),
('dddddddd-0000-0000-0000-000000000012', 'bbbbbbbb-0000-0000-0000-000000000006', 'cccccccc-0000-0000-0000-000000000004', '2025-09-01', 'COMPLETED'),
('dddddddd-0000-0000-0000-000000000013', 'bbbbbbbb-0000-0000-0000-000000000006', 'cccccccc-0000-0000-0000-000000000005', '2026-02-04', 'ENROLLED'),
('dddddddd-0000-0000-0000-000000000014', 'bbbbbbbb-0000-0000-0000-000000000001', 'cccccccc-0000-0000-0000-000000000004', '2026-02-05', 'DROPPED');

-- ---------------- Results ----------------
INSERT INTO result (oid, enrollment_oid, marks, grade, grade_points, remarks) VALUES
('eeeeeeee-0000-0000-0000-000000000001', 'dddddddd-0000-0000-0000-000000000001', 88.00, 'A', 4.00, 'Excellent work'),
('eeeeeeee-0000-0000-0000-000000000002', 'dddddddd-0000-0000-0000-000000000002', 74.00, 'B', 3.00, 'Good'),
('eeeeeeee-0000-0000-0000-000000000003', 'dddddddd-0000-0000-0000-000000000003', 45.00, 'F', 0.00, 'Needs to repeat the course'),
('eeeeeeee-0000-0000-0000-000000000004', 'dddddddd-0000-0000-0000-000000000004', 62.00, 'C', 2.00, 'Satisfactory'),
('eeeeeeee-0000-0000-0000-000000000005', 'dddddddd-0000-0000-0000-000000000005', 91.00, 'A', 4.00, 'Top of the class'),
('eeeeeeee-0000-0000-0000-000000000006', 'dddddddd-0000-0000-0000-000000000006', 79.00, 'B', 3.00, 'Good'),
('eeeeeeee-0000-0000-0000-000000000007', 'dddddddd-0000-0000-0000-000000000008', 55.00, 'C', 2.00, 'Borderline pass'),
('eeeeeeee-0000-0000-0000-000000000008', 'dddddddd-0000-0000-0000-000000000010', 93.00, 'A', 4.00, 'Outstanding'),
('eeeeeeee-0000-0000-0000-000000000009', 'dddddddd-0000-0000-0000-000000000011', 86.00, 'A', 4.00, 'Very good'),
('eeeeeeee-0000-0000-0000-000000000010', 'dddddddd-0000-0000-0000-000000000012', 72.00, 'B', 3.00, 'Good');
