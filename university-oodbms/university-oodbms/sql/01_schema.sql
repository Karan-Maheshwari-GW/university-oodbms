-- =====================================================================
-- University Management System - OODBMS concepts demo (MySQL 8+)
-- Class-table inheritance:  person -> teacher | student -> undergraduate_student | postgraduate_student
-- Every object has an OID (CHAR(36) UUID) that is its identity, independent of attribute values.
-- =====================================================================
DROP DATABASE IF EXISTS university_oodbms;
CREATE DATABASE university_oodbms CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE university_oodbms;

-- ---------------------------------------------------------------------
-- CLASS Person (superclass: shared state + embedded Address value object)
-- ---------------------------------------------------------------------
CREATE TABLE person (
    oid            CHAR(36)     NOT NULL,
    version        BIGINT       NOT NULL DEFAULT 0,
    name           VARCHAR(100) NOT NULL,
    email          VARCHAR(150) NOT NULL,
    date_of_birth  DATE         NULL,
    street         VARCHAR(150) NULL,
    city           VARCHAR(80)  NULL,
    country        VARCHAR(80)  NULL,
    created_at     DATETIME(6)  NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    updated_at     DATETIME(6)  NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    CONSTRAINT pk_person PRIMARY KEY (oid),
    CONSTRAINT uq_person_email UNIQUE (email)
) ENGINE=InnoDB;

-- ---------------------------------------------------------------------
-- CLASS Teacher extends Person
-- ---------------------------------------------------------------------
CREATE TABLE teacher (
    oid          CHAR(36)     NOT NULL,
    employee_no  VARCHAR(30)  NOT NULL,
    department   VARCHAR(100) NULL,
    designation  VARCHAR(80)  NULL,
    CONSTRAINT pk_teacher PRIMARY KEY (oid),
    CONSTRAINT uq_teacher_employee_no UNIQUE (employee_no),
    CONSTRAINT fk_teacher_person FOREIGN KEY (oid) REFERENCES person (oid) ON DELETE CASCADE
) ENGINE=InnoDB;

-- Collection-valued attribute of Teacher
CREATE TABLE teacher_specialization (
    teacher_oid     CHAR(36)     NOT NULL,
    specialization  VARCHAR(100) NOT NULL,
    CONSTRAINT pk_teacher_specialization PRIMARY KEY (teacher_oid, specialization),
    CONSTRAINT fk_specialization_teacher FOREIGN KEY (teacher_oid) REFERENCES teacher (oid) ON DELETE CASCADE
) ENGINE=InnoDB;

-- ---------------------------------------------------------------------
-- CLASS Student extends Person (abstract) and its concrete subclasses
-- ---------------------------------------------------------------------
CREATE TABLE student (
    oid              CHAR(36)    NOT NULL,
    roll_no          VARCHAR(30) NOT NULL,
    enrollment_year  INT         NOT NULL,
    CONSTRAINT pk_student PRIMARY KEY (oid),
    CONSTRAINT uq_student_roll_no UNIQUE (roll_no),
    CONSTRAINT fk_student_person FOREIGN KEY (oid) REFERENCES person (oid) ON DELETE CASCADE
) ENGINE=InnoDB;

CREATE TABLE undergraduate_student (
    oid    CHAR(36)     NOT NULL,
    major  VARCHAR(100) NULL,
    CONSTRAINT pk_undergraduate PRIMARY KEY (oid),
    CONSTRAINT fk_undergraduate_student FOREIGN KEY (oid) REFERENCES student (oid) ON DELETE CASCADE
) ENGINE=InnoDB;

CREATE TABLE postgraduate_student (
    oid            CHAR(36)     NOT NULL,
    thesis_title   VARCHAR(200) NULL,
    supervisor_oid CHAR(36)     NULL,   -- object reference to a Teacher
    CONSTRAINT pk_postgraduate PRIMARY KEY (oid),
    CONSTRAINT fk_postgraduate_student FOREIGN KEY (oid) REFERENCES student (oid) ON DELETE CASCADE,
    CONSTRAINT fk_postgraduate_supervisor FOREIGN KEY (supervisor_oid) REFERENCES teacher (oid) ON DELETE RESTRICT
) ENGINE=InnoDB;

-- ---------------------------------------------------------------------
-- CLASS Course (complex object: embedded Schedule + reference to Teacher)
-- ---------------------------------------------------------------------
CREATE TABLE course (
    oid           CHAR(36)     NOT NULL,
    version       BIGINT       NOT NULL DEFAULT 0,
    code          VARCHAR(20)  NOT NULL,
    title         VARCHAR(150) NOT NULL,
    credit_hours  INT          NOT NULL,
    capacity      INT          NOT NULL,
    teacher_oid   CHAR(36)     NULL,
    day_of_week   VARCHAR(10)  NULL,
    start_time    TIME         NULL,
    end_time      TIME         NULL,
    room          VARCHAR(30)  NULL,
    created_at    DATETIME(6)  NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    updated_at    DATETIME(6)  NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    CONSTRAINT pk_course PRIMARY KEY (oid),
    CONSTRAINT uq_course_code UNIQUE (code),
    CONSTRAINT ck_course_credit CHECK (credit_hours > 0),
    CONSTRAINT ck_course_capacity CHECK (capacity > 0),
    CONSTRAINT fk_course_teacher FOREIGN KEY (teacher_oid) REFERENCES teacher (oid) ON DELETE RESTRICT
) ENGINE=InnoDB;

-- ---------------------------------------------------------------------
-- CLASS Enrollment (association object between Student and Course)
-- ---------------------------------------------------------------------
CREATE TABLE enrollment (
    oid          CHAR(36)    NOT NULL,
    version      BIGINT      NOT NULL DEFAULT 0,
    student_oid  CHAR(36)    NOT NULL,
    course_oid   CHAR(36)    NOT NULL,
    enrolled_on  DATE        NOT NULL,
    status       VARCHAR(20) NOT NULL,
    created_at   DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    updated_at   DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    CONSTRAINT pk_enrollment PRIMARY KEY (oid),
    CONSTRAINT uq_enrollment_student_course UNIQUE (student_oid, course_oid),
    CONSTRAINT ck_enrollment_status CHECK (status IN ('ENROLLED', 'COMPLETED', 'DROPPED')),
    CONSTRAINT fk_enrollment_student FOREIGN KEY (student_oid) REFERENCES student (oid) ON DELETE CASCADE,
    CONSTRAINT fk_enrollment_course FOREIGN KEY (course_oid) REFERENCES course (oid) ON DELETE CASCADE
) ENGINE=InnoDB;

-- ---------------------------------------------------------------------
-- CLASS Result (composed inside Enrollment: 1-to-1, cannot exist alone)
-- ---------------------------------------------------------------------
CREATE TABLE result (
    oid             CHAR(36)     NOT NULL,
    version         BIGINT       NOT NULL DEFAULT 0,
    enrollment_oid  CHAR(36)     NOT NULL,
    marks           DECIMAL(5,2) NOT NULL,
    grade           VARCHAR(2)   NOT NULL,
    grade_points    DECIMAL(3,2) NOT NULL,
    remarks         VARCHAR(255) NULL,
    created_at      DATETIME(6)  NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    updated_at      DATETIME(6)  NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    CONSTRAINT pk_result PRIMARY KEY (oid),
    CONSTRAINT uq_result_enrollment UNIQUE (enrollment_oid),
    CONSTRAINT ck_result_marks CHECK (marks BETWEEN 0 AND 100),
    CONSTRAINT fk_result_enrollment FOREIGN KEY (enrollment_oid) REFERENCES enrollment (oid) ON DELETE CASCADE
) ENGINE=InnoDB;

CREATE INDEX idx_course_teacher      ON course (teacher_oid);
CREATE INDEX idx_enrollment_course   ON enrollment (course_oid);
CREATE INDEX idx_postgrad_supervisor ON postgraduate_student (supervisor_oid);
