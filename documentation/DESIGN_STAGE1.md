# Stage 1 — Database Design & ERD (Review)

## Project
**Lost & Found Management System** (Java Swing + SQL Server/JDBC, DBMS semester project)

---

## 1. Entity Identification and Attributes

### 1.1 USERS
Stores registered system users (students/staff) and administrators.

| Attribute | Description |
|---|---|
| User_ID | Surrogate primary key (IDENTITY) |
| Name | Full name of the user |
| Email | Unique login/contact email |
| Password_Hash | Hashed password (never plain text) |
| Phone | Contact phone number |
| Role | `User` or `Admin` |
| Created_At | Account creation timestamp |

### 1.2 CATEGORIES
Lookup table for item categories.

| Attribute | Description |
|---|---|
| Category_ID | Surrogate primary key (IDENTITY) |
| Category_Name | Unique category name (e.g., Electronics) |
| Description | Category description |

### 1.3 LOCATIONS
Lookup table for campus locations.

| Attribute | Description |
|---|---|
| Location_ID | Surrogate primary key (IDENTITY) |
| Location_Name | Location name (e.g., Library) |
| Description | Location details |

### 1.4 REPORTS
Core transaction table: a lost or found item report posted by a user.

| Attribute | Description |
|---|---|
| Report_ID | Surrogate primary key (IDENTITY) |
| User_ID | FK → USERS (report owner) |
| Category_ID | FK → CATEGORIES |
| Location_ID | FK → LOCATIONS |
| Item_Name | Short item name/title |
| Description | Item details |
| Report_Type | `Lost` or `Found` |
| Report_Date | Date/time the report was created |
| Status | `Open`, `Claimed`, `Resolved`, `Closed` |

### 1.5 CLAIMS
Ownership claims submitted by users against reports. This is an **associative table** resolving the many-to-many relationship between USERS and REPORTS (a user may claim many reports; a report may receive claims from many users).

| Attribute | Description |
|---|---|
| Claim_ID | Surrogate primary key (IDENTITY) |
| Report_ID | FK → REPORTS |
| User_ID | FK → USERS (claimant) |
| Claim_Date | Date/time claim submitted |
| Claim_Description | Evidence/description supporting ownership |
| Claim_Status | `Pending`, `Approved`, `Rejected` |

### 1.6 REPORT_PHOTOS
Photos attached to a report (one report can have multiple photos).

| Attribute | Description |
|---|---|
| Photo_ID | Surrogate primary key (IDENTITY) |
| Report_ID | FK → REPORTS |
| Photo_Path | File system path / reference to the photo |

### 1.7 STATUS_HISTORY
Audit trail of report status changes.

| Attribute | Description |
|---|---|
| History_ID | Surrogate primary key (IDENTITY) |
| Report_ID | FK → REPORTS |
| Old_Status | Previous status (NULL for initial record) |
| New_Status | New status after change |
| Changed_At | Timestamp of the change |

---

## 2. Relationships (Cardinality)

| Relationship | Type | Explanation |
|---|---|---|
| USERS 1 ——< REPORTS | One-to-Many | A user can create many reports; each report belongs to one user. |
| CATEGORIES 1 ——< REPORTS | One-to-Many | A category classifies many reports; each report has one category. |
| LOCATIONS 1 ——< REPORTS | One-to-Many | A location can be linked to many reports; each report has one location. |
| USERS 1 ——< CLAIMS | One-to-Many | A user can submit many claims; each claim is by one user. |
| REPORTS 1 ——< CLAIMS | One-to-Many | A report can receive many claims; each claim targets one report. |
| USERS >——< REPORTS (via CLAIMS) | Many-to-Many | Resolved through the CLAIMS associative table. |
| REPORTS 1 ——< REPORT_PHOTOS | One-to-Many | A report can have many photos; each photo belongs to one report. |
| REPORTS 1 ——< STATUS_HISTORY | One-to-Many | A report can have many status changes; each history entry belongs to one report. |

**Business rule (enforced in app + DB):** a user should not submit duplicate active claims for the same report. A UNIQUE constraint on `(Report_ID, User_ID)` in CLAIMS is used as the composite candidate/business key to prevent duplicates.

---

## 3. Entity Relationship Diagram (ERD)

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

## 4. Relational Schema

- **USERS**(<u>User_ID</u>, Name, Email, Password_Hash, Phone, Role, Created_At)
  - PK: User_ID
  - UNIQUE: Email
- **CATEGORIES**(<u>Category_ID</u>, Category_Name, Description)
  - PK: Category_ID
  - UNIQUE: Category_Name
- **LOCATIONS**(<u>Location_ID</u>, Location_Name, Description)
  - PK: Location_ID
- **REPORTS**(<u>Report_ID</u>, User_ID, Category_ID, Location_ID, Item_Name, Description, Report_Type, Report_Date, Status)
  - PK: Report_ID
  - FK: User_ID → USERS(User_ID)
  - FK: Category_ID → CATEGORIES(Category_ID)
  - FK: Location_ID → LOCATIONS(Location_ID)
- **CLAIMS**(<u>Claim_ID</u>, Report_ID, User_ID, Claim_Date, Claim_Description, Claim_Status)
  - PK: Claim_ID
  - FK: Report_ID → REPORTS(Report_ID)
  - FK: User_ID → USERS(User_ID)
  - UNIQUE (composite candidate key): (Report_ID, User_ID)
- **REPORT_PHOTOS**(<u>Photo_ID</u>, Report_ID, Photo_Path)
  - PK: Photo_ID
  - FK: Report_ID → REPORTS(Report_ID)
- **STATUS_HISTORY**(<u>History_ID</u>, Report_ID, Old_Status, New_Status, Changed_At)
  - PK: History_ID
  - FK: Report_ID → REPORTS(Report_ID)

Notation: <u>underlined</u> = primary key.

---

## 5. Functional Dependencies

### USERS
- User_ID → Name, Email, Password_Hash, Phone, Role, Created_At
- Email → User_ID, Name, Password_Hash, Phone, Role, Created_At (Email is a candidate key)

### CATEGORIES
- Category_ID → Category_Name, Description
- Category_Name → Category_ID, Description

### LOCATIONS
- Location_ID → Location_Name, Description

### REPORTS
- Report_ID → User_ID, Category_ID, Location_ID, Item_Name, Description, Report_Type, Report_Date, Status

### CLAIMS
- Claim_ID → Report_ID, User_ID, Claim_Date, Claim_Description, Claim_Status
- (Report_ID, User_ID) → Claim_ID, Claim_Date, Claim_Description, Claim_Status (composite candidate key; one claim per user per report)

### REPORT_PHOTOS
- Photo_ID → Report_ID, Photo_Path

### STATUS_HISTORY
- History_ID → Report_ID, Old_Status, New_Status, Changed_At

All non-key attributes depend on the whole key, and there are no non-key-to-non-key dependencies.

---

## 6. Candidate Keys & Composite Keys

| Table | Candidate Key(s) | Primary Key Chosen | Composite Key Notes |
|---|---|---|---|
| USERS | User_ID; Email | User_ID | — |
| CATEGORIES | Category_ID; Category_Name | Category_ID | — |
| LOCATIONS | Location_ID | Location_ID | — |
| REPORTS | Report_ID | Report_ID | — |
| CLAIMS | Claim_ID; (Report_ID, User_ID) | Claim_ID | **(Report_ID, User_ID)** is a composite candidate key (enforced UNIQUE) |
| REPORT_PHOTOS | Photo_ID | Photo_ID | Optional composite uniqueness (Report_ID, Photo_Path) can be applied |
| STATUS_HISTORY | History_ID | History_ID | — |

---

## 7. Normalization

### First Normal Form (1NF)
- All tables have atomic (indivisible) attribute values.
- Each table has a primary key.
- No repeating groups/multi-valued columns (photos are separated into REPORT_PHOTOS, not stored as a list in REPORTS).
- Status changes are separated into STATUS_HISTORY.

**Result:** All 7 tables satisfy 1NF.

### Second Normal Form (2NF)
- 2NF requires 1NF and no partial dependency (non-key attribute depending on part of a composite primary key).
- Tables with single-attribute surrogate PKs (USERS, CATEGORIES, LOCATIONS, REPORTS, REPORT_PHOTOS, STATUS_HISTORY) are automatically in 2NF.
- CLAIMS uses surrogate PK Claim_ID. Its composite candidate key (Report_ID, User_ID) determines the other attributes as a whole; Claim_Description/Claim_Date/Claim_Status depend on the full pair (which claim by which user on which report), not on Report_ID alone or User_ID alone.

**Result:** All tables satisfy 2NF.

### Third Normal Form (3NF)
- 3NF requires 2NF and no transitive dependencies (non-key attribute depending on another non-key attribute).
- User details are stored only in USERS (REPORTS stores User_ID, not user name/email).
- Category/Location names stored only in their lookup tables.
- Report details not duplicated in CLAIMS/PHOTOS/STATUS_HISTORY.
- No derived attributes stored (counts/statistics are computed via queries).

**Result:** All tables satisfy 3NF.

### BCNF (Boyce-Codd Normal Form)
- BCNF requires that for every non-trivial functional dependency X → Y, X is a superkey.
- USERS: determinants are User_ID and Email — both candidate keys/superkeys. OK.
- CATEGORIES: Category_ID and Category_Name — both candidate keys. OK.
- LOCATIONS: Location_ID — key. OK.
- REPORTS: Report_ID — key. OK.
- CLAIMS: Claim_ID and (Report_ID, User_ID) — both candidate keys. OK.
- REPORT_PHOTOS: Photo_ID — key. OK.
- STATUS_HISTORY: History_ID — key. OK.

**Result:** The schema satisfies BCNF. No decomposition required.

---

## 8. Constraints (to be implemented in SQL)

- **Primary keys:** all 7 tables (IDENTITY).
- **Foreign keys:** REPORTS.User_ID/Category_ID/Location_ID; CLAIMS.Report_ID/User_ID; REPORT_PHOTOS.Report_ID; STATUS_HISTORY.Report_ID.
- **NOT NULL:** all key/required fields (names, emails, FK IDs, item name, types, statuses, dates).
- **UNIQUE:** USERS.Email, CATEGORIES.Category_Name, CLAIMS(Report_ID, User_ID).
- **CHECK:** USERS.Role IN ('User','Admin'); REPORTS.Report_Type IN ('Lost','Found'); REPORTS.Status IN ('Open','Claimed','Resolved','Closed'); CLAIMS.Claim_Status IN ('Pending','Approved','Rejected').
- **DEFAULT:** USERS.Created_At = SYSDATETIME(); REPORTS.Report_Date = SYSDATETIME(); REPORTS.Status = 'Open'; CLAIMS.Claim_Date = SYSDATETIME(); CLAIMS.Claim_Status = 'Pending'; STATUS_HISTORY.Changed_At = SYSDATETIME().
- **Referential integrity:** ON DELETE NO ACTION (default) to prevent orphaning history; deletes handled carefully in application (or restricted). This keeps audit data safe.

---

## 9. Planned SQL / DB Features Mapping

- **DDL/DML/DQL:** Database.sql (DDL + DML seed) and SQL_Queries.sql (DQL).
- **JOINs:** INNER JOIN (reports with user/category/location), LEFT JOIN (reports with claims/photos), RIGHT JOIN (all categories including those with no reports), SELF JOIN (users who reported both lost and found / paired reports same category).
- **Aggregates:** COUNT, SUM, AVG, MIN, MAX (report counts, claims per report, avg claims, min/max report dates, etc.).
- **GROUP BY / HAVING:** reports per category/location having > threshold, users with multiple claims, etc.
- **Subqueries (>=3):** reports with no claims; users who submitted claims on their own category matches; categories above-average report count; etc.
- **Views (>=2):** `vw_ReportDetails` (joined report view), `vw_OpenLostItems` / `vw_ClaimSummary`.
- **Index (>=1):** non-clustered index on REPORTS(Report_Type, Status, Report_Date) for common browse/filter queries (plus FK-supporting indexes where useful).
- **Transaction:** claim approval (verify pending -> update claim -> update report -> insert status history -> COMMIT/ROLLBACK).

---

## 10. Assumptions / Design Decisions (for review)

1. **CLAIMS as M:N resolver:** satisfies "many-to-many through associative table" requirement while keeping the required 7-table schema.
2. **Unique (Report_ID, User_ID) on CLAIMS:** prevents duplicate claims by same user for same report; also demonstrates a composite candidate key.
3. **Old_Status nullable in STATUS_HISTORY:** allows recording the initial status entry cleanly (Old_Status NULL, New_Status 'Open').
4. **No ON DELETE CASCADE:** safer for audit/integrity in a DBMS project; app/admin will manage deletions in valid order.
5. **Password_Hash:** SHA-256 hash with Java `MessageDigest` (standard library) — simple and acceptable for a semester project (noted in docs; bcrypt/Argon2 would be production choices but would need external libs).
6. **Photo storage:** file path stored in DB; actual image file handled by app/filesystem (keeps DB simple).
7. **Status workflow:** Open → Claimed (when a claim approved) / Resolved / Closed; admin can also manage manually. The approval transaction will set claim to Approved, report to Claimed, and log history.

---

**Review checkpoint:** If this design looks good, I will proceed to Stage 2: generate `database/Database.sql` (DDL + constraints + views + index) and `database/SQL_Queries.sql` (20+ meaningful queries) with realistic sample data (>=10 per major table, >=15 in relationship tables, >=60 total).
