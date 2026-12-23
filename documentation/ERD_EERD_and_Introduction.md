# Lost & Found Management System
## Project Introduction, ERD, and EERD

## 1. Project Introduction
The **Lost & Found Management System** is a database-driven desktop application developed for a university DBMS semester project. It is designed to provide a centralized platform where students can report lost belongings, post found items, search records, and submit ownership claims. Administrators manage users, categories, locations, reports, and claim decisions.

The system is built using **Java Swing** for the GUI, **Microsoft SQL Server** for the database, and **JDBC** for connectivity. The main focus of the project is correct relational database design, data integrity, normalization, and practical SQL implementation. The database stores users, item categories, campus locations, reports, claims, report photos, and status history, enabling transparent tracking of item recovery workflows.

### Objectives
- Provide a structured platform for lost/found reporting.
- Maintain accurate and consistent data using relational constraints.
- Support claim submission and admin verification.
- Demonstrate DBMS concepts (ERD/EERD, normalization, SQL queries, transactions).

### Main Users
- **User (Student/Staff):** registers, logs in, creates reports, browses/searches items, submits claims.
- **Admin:** manages master data, reviews claims, updates report statuses, monitors records.

---

## 2. ERD (Entity Relationship Diagram)
The ERD represents the implemented relational database design.

### Entities
- USERS(User_ID, Name, Email, Password_Hash, Phone, Role, Created_At)
- CATEGORIES(Category_ID, Category_Name, Description)
- LOCATIONS(Location_ID, Location_Name, Description)
- REPORTS(Report_ID, User_ID, Category_ID, Location_ID, Item_Name, Description, Report_Type, Report_Date, Status)
- CLAIMS(Claim_ID, Report_ID, User_ID, Claim_Date, Claim_Description, Claim_Status)
- REPORT_PHOTOS(Photo_ID, Report_ID, Photo_Path)
- STATUS_HISTORY(History_ID, Report_ID, Old_Status, New_Status, Changed_At)

### Relationships
- USERS 1:N REPORTS (creates)
- CATEGORIES 1:N REPORTS (classifies)
- LOCATIONS 1:N REPORTS (occurs at)
- USERS 1:N CLAIMS (submits)
- REPORTS 1:N CLAIMS (receives)
- USERS M:N REPORTS via CLAIMS (associative relationship)
- REPORTS 1:N REPORT_PHOTOS (has)
- REPORTS 1:N STATUS_HISTORY (logs)

```mermaid
erDiagram
    USERS ||--o{ REPORTS : "creates"
    CATEGORIES ||--o{ REPORTS : "classifies"
    LOCATIONS ||--o{ REPORTS : "occurs_at"
    USERS ||--o{ CLAIMS : "submits"
    REPORTS ||--o{ CLAIMS : "receives"
    REPORTS ||--o{ REPORT_PHOTOS : "has"
    REPORTS ||--o{ STATUS_HISTORY : "logs"

    USERS {
        int User_ID PK
        nvarchar Name
        nvarchar Email UK
        nvarchar Password_Hash
        nvarchar Phone
        nvarchar Role
        datetime2 Created_At
    }
    CATEGORIES {
        int Category_ID PK
        nvarchar Category_Name UK
        nvarchar Description
    }
    LOCATIONS {
        int Location_ID PK
        nvarchar Location_Name
        nvarchar Description
    }
    REPORTS {
        int Report_ID PK
        int User_ID FK
        int Category_ID FK
        int Location_ID FK
        nvarchar Item_Name
        nvarchar Description
        nvarchar Report_Type
        datetime2 Report_Date
        nvarchar Status
    }
    CLAIMS {
        int Claim_ID PK
        int Report_ID FK
        int User_ID FK
        datetime2 Claim_Date
        nvarchar Claim_Description
        nvarchar Claim_Status
    }
    REPORT_PHOTOS {
        int Photo_ID PK
        int Report_ID FK
        nvarchar Photo_Path
    }
    STATUS_HISTORY {
        int History_ID PK
        int Report_ID FK
        nvarchar Old_Status
        nvarchar New_Status
        datetime2 Changed_At
    }
```

---

## 3. EERD (Enhanced Entity Relationship Diagram)
The EERD extends the ERD by showing **specialization/generalization**.

### EER Enhancements

#### A. USERS Specialization (Generalization/Specialization)
- **Superclass:** `USERS`
- **Subclasses:** `ADMIN_USER`, `REGULAR_USER`
- **Discriminator:** `Role`
- **Constraint:** Disjoint, Total (every user is either Admin or Regular User)

This means all common attributes are stored in USERS, while role determines permissions/behavior.

#### B. REPORTS Specialization
- **Superclass:** `REPORTS`
- **Subclasses:** `LOST_REPORT`, `FOUND_REPORT`
- **Discriminator:** `Report_Type`
- **Constraint:** Disjoint, Total (every report is either Lost or Found)

This models the two real-world report types while keeping shared report attributes in REPORTS.

### EERD Diagram (Mermaid)
```mermaid
flowchart TB
    %% Superclass USERS
    U[USERS\nUser_ID PK\nName\nEmail UK\nPassword_Hash\nPhone\nRole\nCreated_At]

    ISA1((ISA\nDisjoint, Total\nRole))
    AU[ADMIN_USER\n(manages users/categories/locations\nreviews claims, updates statuses)]
    RU[REGULAR_USER\n(creates reports, submits claims)]

    U --- ISA1
    ISA1 --- AU
    ISA1 --- RU

    %% Superclass REPORTS
    R[REPORTS\nReport_ID PK\nUser_ID FK\nCategory_ID FK\nLocation_ID FK\nItem_Name\nDescription\nReport_Type\nReport_Date\nStatus]

    ISA2((ISA\nDisjoint, Total\nReport_Type))
    LR[LOST_REPORT\n(item reported missing)]
    FR[FOUND_REPORT\n(item reported found)]

    R --- ISA2
    ISA2 --- LR
    ISA2 --- FR

    %% Other entities
    C[CATEGORIES\nCategory_ID PK\nCategory_Name UK\nDescription]
    L[LOCATIONS\nLocation_ID PK\nLocation_Name\nDescription]
    CL[CLAIMS\nClaim_ID PK\nReport_ID FK\nUser_ID FK\nClaim_Date\nClaim_Description\nClaim_Status]
    P[REPORT_PHOTOS\nPhoto_ID PK\nReport_ID FK\nPhoto_Path]
    SH[STATUS_HISTORY\nHistory_ID PK\nReport_ID FK\nOld_Status\nNew_Status\nChanged_At]

    %% Relationships
    U -->|1 creates N| R
    C -->|1 classifies N| R
    L -->|1 occurs_at N| R
    U -->|1 submits N| CL
    R -->|1 receives N| CL
    R -->|1 has N| P
    R -->|1 logs N| SH

    %% M:N note
    CL -. resolves M:N .- U
    CL -. resolves M:N .- R
```

### EERD to Relational Mapping (Implementation Note)
The EER specializations are mapped to the implemented SQL Server schema using the **single-table/superclass mapping** approach (appropriate for simple disjoint specializations):

- `USERS` specialization is implemented as one `USERS` table with `Role` discriminator (`User`/`Admin`).
- `REPORTS` specialization is implemented as one `REPORTS` table with `Report_Type` discriminator (`Lost`/`Found`).

This preserves EER semantics while keeping the schema simple, normalized, and consistent with the project constraints.
