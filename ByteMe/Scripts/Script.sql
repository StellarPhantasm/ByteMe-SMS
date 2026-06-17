CREATE TABLE grades (
    student_id TEXT NOT NULL,
    subject_code TEXT NOT NULL,
    percentage REAL,
    equivalent TEXT,
    status TEXT,
    PRIMARY KEY (student_id, subject_code),
    FOREIGN KEY (student_id) REFERENCES students(id),
    FOREIGN KEY (subject_code) REFERENCES subjects(code)
);