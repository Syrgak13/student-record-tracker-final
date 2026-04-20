# Student Record Tracker Presentation

Student: Syrgak Tabyldiev

Repository: https://github.com/Syrgak13/student-record-tracker-final

## Slide 1: Title

Student Record Tracker

A Java command-line system for managing student grades, attendance, personal details, guardian contacts, and notes.

## Slide 2: Project Purpose

The project helps a school or teacher keep student records organized in one file-based application. It can add, view, search, update, delete, import, and export student records.

## Slide 3: Main Features

- CRUD operations for student records.
- Menu-based command-line interface.
- Input validation for required fields, emails, phones, dates, GPA, and attendance.
- Persistent storage in `data/students.csv`.
- CSV and JSON import/export.
- Error handling for invalid inputs and missing files.

## Slide 4: OOP Principles

Encapsulation: private fields with getters and setters in `Person`, `Student`, and `ImportResult`.

Inheritance: `Student` extends the abstract parent class `Person`.

Polymorphism: `Student` overrides display behavior from `Person`, and exporters share the `StudentExporter` interface.

## Slide 5: Project Structure

- `Main`: application entry point.
- `StudentTrackerApp`: menus and prompts.
- `StudentRepository`: CRUD and file persistence.
- `InputValidator`: validation rules.
- `CsvStudentExporter` and `JsonStudentExporter`: export behavior.
- `CsvUtil`, `JsonUtil`, and `StudentFileMapper`: file parsing and mapping.

## Slide 6: Data Storage

The main data file is `data/students.csv`. It includes student ID, name, email, phone, address, date of birth, grade level, class group, GPA, attendance, guardian information, and notes.

## Slide 7: Import And Export

The application can import CSV or JSON files from a path entered by the user. It can export the current records to `exports/students_export.csv` or `exports/students_export.json`.

## Slide 8: Demo Steps

1. Compile with `javac -d out src\*.java`.
2. Run with `java -cp out Main`.
3. Show all records.
4. Search for `STU-0001`.
5. Add a new student and demonstrate invalid email validation.
6. Update the new record.
7. Export to JSON or CSV.
8. Delete the test record.

## Slide 9: Example Questions And Answers

Question: Where is encapsulation used?

Answer: The model classes keep fields private and expose controlled getters and setters. For example, `Student.setGpa()` validates that GPA is between 0.0 and 4.0 before changing the field.

Question: How does the app keep data after closing?

Answer: `StudentRepository` saves records to `data/students.csv` after create, update, delete, import, and exit. On startup it loads that file back into memory.

Question: Where is polymorphism demonstrated?

Answer: `Student` overrides `toDisplayRow()` from `Person`, and the repository can use either `CsvStudentExporter` or `JsonStudentExporter` through the same `StudentExporter` interface.

## Slide 10: Conclusion

Student Record Tracker meets the assignment requirements with a clean Java CLI, modular code, OOP principles, persistent files, and import/export support.
