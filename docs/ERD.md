# ERD Description

## Entities

### students

- student_id: Primary key
- student_name
- email
- phone
- programme
- year_of_study

### activities

- activity_id: Primary key
- activity_name
- category
- activity_date
- venue
- capacity
- description

### registrations

- registration_id: Primary key
- student_id: Foreign key to students
- activity_id: Foreign key to activities
- registration_date
- status

### attendance_records

- attendance_id: Primary key
- registration_id: Foreign key to registrations
- attendance_status
- remarks
- recorded_at

## Relationships

- One student can make many registrations.
- One activity can have many registrations.
- One registration has one attendance record.

```mermaid
erDiagram
    STUDENTS ||--o{ REGISTRATIONS : makes
    ACTIVITIES ||--o{ REGISTRATIONS : receives
    REGISTRATIONS ||--o| ATTENDANCE_RECORDS : has

    STUDENTS {
        number student_id PK
        string student_name
        string email
        string phone
        string programme
        number year_of_study
    }

    ACTIVITIES {
        number activity_id PK
        string activity_name
        string category
        date activity_date
        string venue
        number capacity
        string description
    }

    REGISTRATIONS {
        number registration_id PK
        number student_id FK
        number activity_id FK
        timestamp registration_date
        string status
    }

    ATTENDANCE_RECORDS {
        number attendance_id PK
        number registration_id FK
        string attendance_status
        string remarks
        timestamp recorded_at
    }
```
