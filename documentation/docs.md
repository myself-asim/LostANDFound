# Lost & Found Management System
## Database Management Systems (DBMS) Semester Project Documentation

---

## 1. Project Title
**Lost & Found Management System**  
A Java Swing desktop application connected to Microsoft SQL Server using JDBC.

## 2. Introduction
The Lost & Found Management System is a desktop-based application designed to help university students and administrators manage lost and found belongings. The system provides a structured database-backed platform where users can report lost/found items, search records, submit ownership claims, and track claim status. Administrators can manage master data, review claims, and maintain report workflows.

This project demonstrates core DBMS concepts including ER modeling, relational schema design, normalization, SQL constraints, joins, aggregate queries, subqueries, views, indexing, and JDBC transactions.

## 3. Background
In universities, lost items are often reported through informal channels (social media, notice boards, word of mouth). This leads to poor traceability, duplicate reports, and no clear claim verification process. A centralized database system improves data consistency, searchability, and accountability.

## 4. Problem Statement
Students lose personal belongings on campus and have no reliable centralized system to report lost items, publish found items, and verify ownership claims. Manual handling makes it difficult to track item status, prevent duplicate claims, and maintain an auditable history of changes.

## 5. Project Objectives
- Design a normalized relational database for lost and found management.
- Implement the database in Microsoft SQL Server with proper integrity constraints.
- Build a Java Swing desktop application connected via JDBC.
- Support user registration/login with role-based access (User/Admin).
- Enable reporting, browsing, searching, and claiming of items.
- Demonstrate DBMS concepts (joins, aggregates, subqueries, views, index, transactions).
- Maintain status history and safe claim approval workflow.

## 6. Project Scope
**In scope:**
- Desktop application (Java Swing) for local use.
- SQL Server database (`LostAndFoundDB`) with 7 tables.
- User authentication and role-based features.
- CRUD operations for reports and admin-managed master data.
- Claim submission and admin approval/rejection.
- Dashboard statistics from live database queries.
- SQL scripts with sample data and 20+ queries.

**Out of scope:**
- Web/mobile application.
- Real-time notifications/email/SMS.
- External file storage services.
- Enterprise frameworks (Spring, Hibernate, Maven/Gradle).

## 7. Main Users
| User | Responsibilities |
|---|---|
| Student/User | Register/login, report lost/found items, browse/search reports, submit claims, track own claims/reports |
| Administrator | Manage users/categories/locations, review reports, approve/reject claims, update statuses, view statistics |

## 8. Functional Requirements
### User
- Register with name, email, phone, password.
- Log in using email and password.
- Create lost/found item reports.
- Edit/delete own reports.
- Browse and search reports by keyword/type/category/location.
- Submit ownership claim for a report.
- View own submitted claims and statuses.

### Admin
- View all users and update roles.
- Add/edit/delete categories and locations.
- View and manage all reports.
- Update report status (Open/Claimed/Resolved/Closed).
- Approve or reject pending claims.
- View dashboard statistics.

## 9. Non-Functional Requirements
- **Usability:** Clean light-themed Swing interface with consistent layout.
- **Security:** Passwords stored as SHA-256 hashes; PreparedStatements used for SQL input.
- **Integrity:** Primary/foreign keys, UNIQUE, CHECK, DEFAULT, NOT NULL constraints.
- **Reliability:** JDBC transactions for critical multi-step operations.
- **Maintainability:** Simple DAO-based separation of SQL and GUI code.
- **Portability:** Runs on Kali Linux with JDK and SQL Server JDBC driver (no Maven/Gradle).

## 10. Technology Stack
| Component | Technology |
|---|---|
| Language | Java (JDK 8+) |
| GUI | Java Swing (AWT where necessary) |
| Database | Microsoft SQL Server |
| Connectivity | JDBC (Microsoft SQL Server JDBC Driver) |
| IDE | VS Code / NetBeans |
| OS | Kali Linux |
| Build | None (manual javac/java) |
| Documentation | Markdown |

## 11. System Architecture
The application uses a simple layered structure:

```text
Swing GUI (gui/*)
    -> DAO classes (dao/*)  [SQL + JDBC]
        -> DBConnection (database/DBConnection.java)
            -> Microsoft SQL Server (LostAndFoundDB)
```

- **GUI layer:** Frames/panels handle user interaction and validation.
- **DAO layer:** Executes SQL queries/updates using PreparedStatements.
- **Model layer:** POJOs (`User`, `Report`, `Claim`, `Category`, `Location`).
- **Database layer:** SQL Server stores persistent data and enforces constraints.

No service/repository/framework abstraction is added (kept simple as required).

## 12. Entity Descriptions
1. **USERS**: Stores user/admin accounts.
2. **CATEGORIES**: Lookup table for item categories.
3. **LOCATIONS**: Lookup table for campus locations.
4. **REPORTS**: Lost/found item reports posted by users.
5. **CLAIMS**: Ownership claims made by users on reports (associative table for M:N).
6. **REPORT_PHOTOS**: Photo paths linked to reports.
7. **STATUS_HISTORY**: Audit log of report status changes.

## 13. Entity Attributes
### USERS
- User_ID (PK, INT, IDENTITY), Name (NVARCHAR), Email (NVARCHAR, UNIQUE), Password_Hash (NVARCHAR), Phone (NVARCHAR), Role (NVARCHAR, CHECK), Created_At (DATETIME2, DEFAULT)

### CATEGORIES
- Category_ID (PK), Category_Name (UNIQUE), Description

### LOCATIONS
- Location_ID (PK), Location_Name, Description

### REPORTS
- Report_ID (PK), User_ID (FK), Category_ID (FK), Location_ID (FK), Item_Name, Description, Report_Type (CHECK), Report_Date (DEFAULT), Status (CHECK)

### CLAIMS
- Claim_ID (PK), Report_ID (FK), User_ID (FK), Claim_Date (DEFAULT), Claim_Description, Claim_Status (CHECK), UNIQUE(Report_ID, User_ID)

### REPORT_PHOTOS
- Photo_ID (PK), Report_ID (FK), Photo_Path

### STATUS_HISTORY
- History_ID (PK), Report_ID (FK), Old_Status (nullable/check), New_Status (check), Changed_At (DEFAULT)

## 14. ER Diagram
ERD source: `documentation/ERD.mmd` (Mermaid).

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

## 15. Relational Schema
- USERS(<u>User_ID</u>, Name, Email, Password_Hash, Phone, Role, Created_At)
- CATEGORIES(<u>Category_ID</u>, Category_Name, Description)
- LOCATIONS(<u>Location_ID</u>, Location_Name, Description)
- REPORTS(<u>Report_ID</u>, User_ID, Category_ID, Location_ID, Item_Name, Description, Report_Type, Report_Date, Status)
- CLAIMS(<u>Claim_ID</u>, Report_ID, User_ID, Claim_Date, Claim_Description, Claim_Status)
- REPORT_PHOTOS(<u>Photo_ID</u>, Report_ID, Photo_Path)
- STATUS_HISTORY(<u>History_ID</u>, Report_ID, Old_Status, New_Status, Changed_At)

Foreign keys: REPORTS(User_ID,Category_ID,Location_ID), CLAIMS(Report_ID,User_ID), REPORT_PHOTOS(Report_ID), STATUS_HISTORY(Report_ID).

## 16. Relationship Explanations
- **USERS to REPORTS (1:N):** one user can create many reports.
- **CATEGORIES to REPORTS (1:N):** one category can classify many reports.
- **LOCATIONS to REPORTS (1:N):** one location can be associated with many reports.
- **USERS to CLAIMS (1:N):** one user can submit many claims.
- **REPORTS to CLAIMS (1:N):** one report can receive many claims.
- **USERS to REPORTS via CLAIMS (M:N):** a user can claim many reports and a report can be claimed by many users; resolved by CLAIMS associative table.
- **REPORTS to REPORT_PHOTOS (1:N):** one report can have multiple photos.
- **REPORTS to STATUS_HISTORY (1:N):** one report can have many status changes.

## 17. Functional Dependencies
- USERS: `User_ID -> Name, Email, Password_Hash, Phone, Role, Created_At`; `Email -> User_ID, Name, Password_Hash, Phone, Role, Created_At`
- CATEGORIES: `Category_ID -> Category_Name, Description`; `Category_Name -> Category_ID, Description`
- LOCATIONS: `Location_ID -> Location_Name, Description`
- REPORTS: `Report_ID -> User_ID, Category_ID, Location_ID, Item_Name, Description, Report_Type, Report_Date, Status`
- CLAIMS: `Claim_ID -> Report_ID, User_ID, Claim_Date, Claim_Description, Claim_Status`; `(Report_ID, User_ID) -> Claim_ID, Claim_Date, Claim_Description, Claim_Status`
- REPORT_PHOTOS: `Photo_ID -> Report_ID, Photo_Path`
- STATUS_HISTORY: `History_ID -> Report_ID, Old_Status, New_Status, Changed_At`

## 18. Candidate Keys
| Table | Candidate Keys | Selected PK | Composite Key |
|---|---|---|---|
| USERS | User_ID, Email | User_ID | No |
| CATEGORIES | Category_ID, Category_Name | Category_ID | No |
| LOCATIONS | Location_ID | Location_ID | No |
| REPORTS | Report_ID | Report_ID | No |
| CLAIMS | Claim_ID, (Report_ID, User_ID) | Claim_ID | Yes: (Report_ID, User_ID) |
| REPORT_PHOTOS | Photo_ID | Photo_ID | No |
| STATUS_HISTORY | History_ID | History_ID | No |

## 19. Normalization (1NF, 2NF, 3NF)
### 1NF
- All attributes are atomic.
- No repeating groups (photos and status history moved to separate tables).
- Each table has a primary key.

### 2NF
- Database is in 1NF.
- All non-key attributes depend on the full primary key.
- Tables with single-column PKs satisfy 2NF directly.
- In CLAIMS, attributes depend on Claim_ID and also on the full composite candidate key (Report_ID, User_ID), not on a part of it.

### 3NF
- Database is in 2NF.
- No transitive dependencies among non-key attributes.
- User/category/location details are not duplicated in REPORTS; only foreign keys are stored.
- Report details are not duplicated in CLAIMS/PHOTOS/STATUS_HISTORY.

## 20. BCNF Explanation
BCNF requires every determinant in a non-trivial functional dependency to be a superkey.
- USERS: determinants User_ID and Email are candidate keys.
- CATEGORIES: Category_ID and Category_Name are candidate keys.
- CLAIMS: Claim_ID and (Report_ID, User_ID) are candidate keys.
- All other tables have single-attribute determinants (primary keys).

Therefore the schema satisfies BCNF and no decomposition is required.

## 21. Database Implementation
Implemented in `database/Database.sql` (SQL Server T-SQL):
- Creates `LostAndFoundDB`.
- Creates 7 tables with constraints.
- Creates 2 views (`vw_ReportDetails`, `vw_ClaimSummary`).
- Creates 1 non-clustered index (`IX_REPORTS_Type_Status_Date`).
- Inserts realistic sample data.

Sample data totals:
- USERS: 10
- CATEGORIES: 10
- LOCATIONS: 10
- REPORTS: 16
- CLAIMS: 15
- REPORT_PHOTOS: 15
- STATUS_HISTORY: 24
- **Total: 100 records**

## 22. Constraints
- **Primary Keys:** all 7 tables.
- **Foreign Keys:** REPORTS->USERS/CATEGORIES/LOCATIONS; CLAIMS->REPORTS/USERS; REPORT_PHOTOS->REPORTS; STATUS_HISTORY->REPORTS.
- **NOT NULL:** required fields (IDs, names, emails, hashes, report/claim fields, dates/statuses).
- **UNIQUE:** USERS.Email, CATEGORIES.Category_Name, CLAIMS(Report_ID, User_ID).
- **CHECK:** USERS.Role, REPORTS.Report_Type, REPORTS.Status, CLAIMS.Claim_Status, STATUS_HISTORY statuses.
- **DEFAULT:** timestamps and default statuses (`Open`, `Pending`).

## 23. SQL Queries and Explanations
`database/SQL_Queries.sql` contains 21 queries (20+). Highlights:

| Query | Concept | Purpose |
|---|---|---|
| Q1 | SELECT/WHERE/ORDER BY | List open lost reports |
| Q2 | INNER JOIN | Report details with reporter/category/location |
| Q3 | LEFT JOIN + COUNT | Reports with claim counts including zero |
| Q4 | RIGHT JOIN | All categories including those without reports |
| Q5 | SELF JOIN | Users who posted both lost and found reports |
| Q6 | COUNT aggregates | Dashboard totals |
| Q7 | SUM/AVG/MIN/MAX | Claim statistics |
| Q8 | GROUP BY | Reports per category |
| Q9 | GROUP BY + HAVING | Locations with more than 1 report |
| Q10 | Subquery (NOT IN) | Reports with no claims |
| Q11 | Subquery (IN) | Users who submitted claims |
| Q12 | Nested subquery + HAVING | Categories above average report count |
| Q13 | View query | Open found items from `vw_ReportDetails` |
| Q14 | View query | Pending claims from `vw_ClaimSummary` |
| Q15 | LIKE filter | Keyword/type search pattern |
| Q16 | INSERT | Add location (DML) |
| Q17 | UPDATE | Update report status (DML) |
| Q18 | DELETE | Delete photo record (DML) |
| Q19 | Transaction | Approve claim with COMMIT/ROLLBACK |
| Q20 | Audit join | Status history trail |
| Q21 | Conditional aggregation | Reports per user by type |

## 24. Views and Indexes
### Views
- **vw_ReportDetails:** Joins REPORTS, USERS, CATEGORIES, LOCATIONS for display/search.
- **vw_ClaimSummary:** Joins CLAIMS, REPORTS, USERS for claim review.

### Index
- **IX_REPORTS_Type_Status_Date** on `REPORTS(Report_Type, Status, Report_Date DESC)` including common display columns.  
  Supports common browse/filter queries by type/status and recent ordering.

## 25. Transaction Implementation
Implemented in both SQL (`SQL_Queries.sql` Q19) and JDBC (`dao/ClaimDAO.java#approveClaim`).

**Claim approval transaction (JDBC):**
1. Set `autoCommit(false)`.
2. Verify claim exists and is `Pending` (read claim + report status).
3. Update claim to `Approved`.
4. Reject other pending claims for the same report (workflow consistency).
5. Update report status to `Claimed`.
6. Insert `STATUS_HISTORY` row (Old_Status -> Claimed).
7. `commit()` if all succeed.
8. `rollback()` in catch block on any failure.
9. Restore `autoCommit(true)` in finally.

This ensures claim/report/history updates are atomic.

## 26. Application Screenshots Placeholders
Add screenshots after running the application:

- `screenshots/login.png` - Login screen
- `screenshots/register.png` - Registration screen
- `screenshots/dashboard.png` - Dashboard with statistics
- `screenshots/browse_reports.png` - Browse/search reports
- `screenshots/report_form.png` - Create/edit report dialog
- `screenshots/claims.png` - Claims panel
- `screenshots/admin_panel.png` - Admin management panel

## 27. Testing
### Database Tests
- Executed `Database.sql` to create schema and insert sample data.
- Verified PK/FK/UNIQUE/CHECK constraints by valid and invalid insert attempts.
- Ran `SQL_Queries.sql` queries to validate joins, aggregates, subqueries, views, and transaction.

### Application Tests (manual)
- Register new user (valid/invalid input, duplicate email).
- Login with valid/invalid credentials.
- Create/edit/delete report (owner/admin permissions).
- Search/filter reports.
- Submit claim (duplicate/own report/closed report validation).
- Admin approve/reject claim (transaction and status update).
- Admin manage categories/locations/users.
- Dashboard stats refresh from database.

### Environment Test
- Java source compiled with `javac` on Linux (no Maven/Gradle).
- Runtime requires SQL Server + JDBC driver on classpath.

## 28. Limitations
- Password hashing uses SHA-256 (no salt/work factor); acceptable for coursework but not production-grade.
- Photo handling stores file paths only (no upload/storage service).
- No pagination for very large tables.
- No email/notification system.
- Basic input validation (can be extended).
- Deletion restricted when records are referenced to preserve integrity.

## 29. Future Improvements
- Add salted password hashing (bcrypt/Argon2) via approved library.
- Add photo upload/preview support.
- Add pagination and advanced filters.
- Add report export (CSV/PDF).
- Add email notifications for claim decisions.
- Add audit log for admin actions and user profile management.

## 30. Conclusion
This project delivers a complete DBMS-focused Lost & Found Management System with a normalized SQL Server database and a functional Java Swing desktop interface. It demonstrates schema design, relational integrity, SQL querying, views/indexing, and transaction-safe claim processing through JDBC. The system meets the semester project requirements while remaining simple, understandable, and runnable on Kali Linux without Maven or Gradle.
