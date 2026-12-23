/*
    Lost & Found Management System
    Database: LostAndFoundDB
    DBMS: Microsoft SQL Server (T-SQL)

    This script:
    1. Creates the database
    2. Creates tables with constraints
    3. Creates views and an index
    4. Inserts realistic sample data

    Run in SQL Server Management Studio (SSMS) or sqlcmd.
*/

IF DB_ID('LostAndFoundDB') IS NOT NULL
BEGIN
    ALTER DATABASE LostAndFoundDB SET SINGLE_USER WITH ROLLBACK IMMEDIATE;
    DROP DATABASE LostAndFoundDB;
END;
GO

CREATE DATABASE LostAndFoundDB;
GO

USE LostAndFoundDB;
GO

/* =========================================================
   1. TABLES (DDL)
   ========================================================= */

CREATE TABLE dbo.USERS (
    User_ID       INT IDENTITY(1,1) NOT NULL,
    Name          NVARCHAR(100)     NOT NULL,
    Email         NVARCHAR(150)     NOT NULL,
    Password_Hash NVARCHAR(255)     NOT NULL,
    Phone         NVARCHAR(20)      NULL,
    Role          NVARCHAR(10)      NOT NULL CONSTRAINT DF_USERS_Role DEFAULT ('User'),
    Created_At    DATETIME2(0)      NOT NULL CONSTRAINT DF_USERS_CreatedAt DEFAULT (SYSDATETIME()),
    CONSTRAINT PK_USERS PRIMARY KEY (User_ID),
    CONSTRAINT UQ_USERS_Email UNIQUE (Email),
    CONSTRAINT CK_USERS_Role CHECK (Role IN ('User', 'Admin'))
);
GO

CREATE TABLE dbo.CATEGORIES (
    Category_ID   INT IDENTITY(1,1) NOT NULL,
    Category_Name NVARCHAR(100)     NOT NULL,
    Description   NVARCHAR(255)     NULL,
    CONSTRAINT PK_CATEGORIES PRIMARY KEY (Category_ID),
    CONSTRAINT UQ_CATEGORIES_Name UNIQUE (Category_Name)
);
GO

CREATE TABLE dbo.LOCATIONS (
    Location_ID   INT IDENTITY(1,1) NOT NULL,
    Location_Name NVARCHAR(100)     NOT NULL,
    Description   NVARCHAR(255)     NULL,
    CONSTRAINT PK_LOCATIONS PRIMARY KEY (Location_ID)
);
GO

CREATE TABLE dbo.REPORTS (
    Report_ID   INT IDENTITY(1,1) NOT NULL,
    User_ID     INT               NOT NULL,
    Category_ID INT               NOT NULL,
    Location_ID INT               NOT NULL,
    Item_Name   NVARCHAR(120)     NOT NULL,
    Description NVARCHAR(500)     NOT NULL,
    Report_Type NVARCHAR(10)      NOT NULL,
    Report_Date DATETIME2(0)      NOT NULL CONSTRAINT DF_REPORTS_ReportDate DEFAULT (SYSDATETIME()),
    Status      NVARCHAR(10)      NOT NULL CONSTRAINT DF_REPORTS_Status DEFAULT ('Open'),
    CONSTRAINT PK_REPORTS PRIMARY KEY (Report_ID),
    CONSTRAINT FK_REPORTS_USERS FOREIGN KEY (User_ID) REFERENCES dbo.USERS(User_ID),
    CONSTRAINT FK_REPORTS_CATEGORIES FOREIGN KEY (Category_ID) REFERENCES dbo.CATEGORIES(Category_ID),
    CONSTRAINT FK_REPORTS_LOCATIONS FOREIGN KEY (Location_ID) REFERENCES dbo.LOCATIONS(Location_ID),
    CONSTRAINT CK_REPORTS_Type CHECK (Report_Type IN ('Lost', 'Found')),
    CONSTRAINT CK_REPORTS_Status CHECK (Status IN ('Open', 'Claimed', 'Resolved', 'Closed'))
);
GO

CREATE TABLE dbo.CLAIMS (
    Claim_ID          INT IDENTITY(1,1) NOT NULL,
    Report_ID         INT               NOT NULL,
    User_ID           INT               NOT NULL,
    Claim_Date        DATETIME2(0)      NOT NULL CONSTRAINT DF_CLAIMS_ClaimDate DEFAULT (SYSDATETIME()),
    Claim_Description NVARCHAR(500)     NOT NULL,
    Claim_Status      NVARCHAR(10)      NOT NULL CONSTRAINT DF_CLAIMS_Status DEFAULT ('Pending'),
    CONSTRAINT PK_CLAIMS PRIMARY KEY (Claim_ID),
    CONSTRAINT FK_CLAIMS_REPORTS FOREIGN KEY (Report_ID) REFERENCES dbo.REPORTS(Report_ID),
    CONSTRAINT FK_CLAIMS_USERS FOREIGN KEY (User_ID) REFERENCES dbo.USERS(User_ID),
    CONSTRAINT CK_CLAIMS_Status CHECK (Claim_Status IN ('Pending', 'Approved', 'Rejected')),
    CONSTRAINT UQ_CLAIMS_Report_User UNIQUE (Report_ID, User_ID) -- composite candidate key / prevents duplicate claim
);
GO

CREATE TABLE dbo.REPORT_PHOTOS (
    Photo_ID   INT IDENTITY(1,1) NOT NULL,
    Report_ID  INT               NOT NULL,
    Photo_Path NVARCHAR(300)     NOT NULL,
    CONSTRAINT PK_REPORT_PHOTOS PRIMARY KEY (Photo_ID),
    CONSTRAINT FK_REPORT_PHOTOS_REPORTS FOREIGN KEY (Report_ID) REFERENCES dbo.REPORTS(Report_ID)
);
GO

CREATE TABLE dbo.STATUS_HISTORY (
    History_ID INT IDENTITY(1,1) NOT NULL,
    Report_ID  INT               NOT NULL,
    Old_Status NVARCHAR(10)      NULL,
    New_Status NVARCHAR(10)      NOT NULL,
    Changed_At DATETIME2(0)      NOT NULL CONSTRAINT DF_STATUS_HISTORY_ChangedAt DEFAULT (SYSDATETIME()),
    CONSTRAINT PK_STATUS_HISTORY PRIMARY KEY (History_ID),
    CONSTRAINT FK_STATUS_HISTORY_REPORTS FOREIGN KEY (Report_ID) REFERENCES dbo.REPORTS(Report_ID),
    CONSTRAINT CK_STATUS_HISTORY_NewStatus CHECK (New_Status IN ('Open', 'Claimed', 'Resolved', 'Closed')),
    CONSTRAINT CK_STATUS_HISTORY_OldStatus CHECK (Old_Status IS NULL OR Old_Status IN ('Open', 'Claimed', 'Resolved', 'Closed'))
);
GO

/* =========================================================
   2. INDEX (non-clustered for common browse/filter queries)
   ========================================================= */
CREATE NONCLUSTERED INDEX IX_REPORTS_Type_Status_Date
ON dbo.REPORTS (Report_Type, Status, Report_Date DESC)
INCLUDE (Item_Name, Category_ID, Location_ID, User_ID);
GO

/* =========================================================
   3. VIEWS
   ========================================================= */
CREATE VIEW dbo.vw_ReportDetails AS
SELECT
    r.Report_ID,
    r.Item_Name,
    r.Description,
    r.Report_Type,
    r.Report_Date,
    r.Status,
    u.User_ID,
    u.Name        AS Reporter_Name,
    u.Email       AS Reporter_Email,
    c.Category_ID,
    c.Category_Name,
    l.Location_ID,
    l.Location_Name
FROM dbo.REPORTS r
INNER JOIN dbo.USERS u      ON r.User_ID = u.User_ID
INNER JOIN dbo.CATEGORIES c ON r.Category_ID = c.Category_ID
INNER JOIN dbo.LOCATIONS l  ON r.Location_ID = l.Location_ID;
GO

CREATE VIEW dbo.vw_ClaimSummary AS
SELECT
    cl.Claim_ID,
    cl.Claim_Date,
    cl.Claim_Status,
    cl.Claim_Description,
    cl.Report_ID,
    r.Item_Name,
    r.Report_Type,
    r.Status      AS Report_Status,
    cl.User_ID    AS Claimant_User_ID,
    u.Name        AS Claimant_Name,
    u.Email       AS Claimant_Email
FROM dbo.CLAIMS cl
INNER JOIN dbo.REPORTS r ON cl.Report_ID = r.Report_ID
INNER JOIN dbo.USERS u   ON cl.User_ID = u.User_ID;
GO

/* =========================================================
   4. SAMPLE DATA (DML)
   Passwords (for demo): admin123 for Admin, password123 for Users
   Hash algorithm: SHA-256 hex
   ========================================================= */

-- USERS (10 records)
INSERT INTO dbo.USERS (Name, Email, Password_Hash, Phone, Role, Created_At) VALUES
('System Admin',   'admin@university.edu',    '240be518fabd2724ddb6f04eeb1da5967448d7e831c08c8fa822809f74c720a9', '0300-1000001', 'Admin', '2026-01-05 09:00:00'),
('Ali Raza',       'ali.raza@university.edu', 'ef92b778bafe771e89245b89ecbc08a44a4e166c06659911881f383d4473e94f', '0301-2000002', 'User',  '2026-01-10 10:15:00'),
('Sara Khan',      'sara.khan@university.edu','ef92b778bafe771e89245b89ecbc08a44a4e166c06659911881f383d4473e94f', '0302-3000003', 'User',  '2026-01-12 11:30:00'),
('Usman Ahmed',    'usman.ahmed@university.edu','ef92b778bafe771e89245b89ecbc08a44a4e166c06659911881f383d4473e94f', '0303-4000004', 'User',  '2026-01-15 08:45:00'),
('Hina Malik',     'hina.malik@university.edu','ef92b778bafe771e89245b89ecbc08a44a4e166c06659911881f383d4473e94f', '0304-5000005', 'User',  '2026-01-18 14:20:00'),
('Bilal Hussain',  'bilal.hussain@university.edu','ef92b778bafe771e89245b89ecbc08a44a4e166c06659911881f383d4473e94f', '0305-6000006', 'User',  '2026-01-20 09:50:00'),
('Ayesha Noor',    'ayesha.noor@university.edu','ef92b778bafe771e89245b89ecbc08a44a4e166c06659911881f383d4473e94f', '0306-7000007', 'User',  '2026-01-22 13:10:00'),
('Hamza Tariq',    'hamza.tariq@university.edu','ef92b778bafe771e89245b89ecbc08a44a4e166c06659911881f383d4473e94f', '0307-8000008', 'User',  '2026-01-25 16:05:00'),
('Fatima Zahra',   'fatima.zahra@university.edu','ef92b778bafe771e89245b89ecbc08a44a4e166c06659911881f383d4473e94f', '0308-9000009', 'User',  '2026-01-28 12:40:00'),
('Zain Ali',       'zain.ali@university.edu', 'ef92b778bafe771e89245b89ecbc08a44a4e166c06659911881f383d4473e94f', '0309-1100010', 'User',  '2026-02-01 10:00:00');
GO

-- CATEGORIES (10 records)
INSERT INTO dbo.CATEGORIES (Category_Name, Description) VALUES
('Electronics',      'Phones, laptops, chargers, earphones, and other electronic devices'),
('Books',            'Textbooks, notebooks, and reading materials'),
('ID Cards',         'University ID cards, access cards, and badges'),
('Clothing',         'Jackets, caps, scarves, and wearable items'),
('Accessories',      'Watches, glasses, jewelry, and small personal items'),
('Bags',             'Backpacks, handbags, laptop bags, and pouches'),
('Keys',             'Room keys, vehicle keys, and keychains'),
('Documents',        'Files, certificates, letters, and printed documents'),
('Sports Equipment', 'Sports gear such as bats, balls, and gym items'),
('Other',            'Miscellaneous items not listed in other categories');
GO

-- LOCATIONS (10 records)
INSERT INTO dbo.LOCATIONS (Location_Name, Description) VALUES
('Main Library',        'Central university library and reading halls'),
('Computer Lab A',      'CS department computer lab, first floor'),
('Cafeteria',           'Main student cafeteria and seating area'),
('Sports Ground',       'Outdoor sports ground and track'),
('Parking Lot',         'University parking area near main gate'),
('Auditorium',          'Main auditorium and event hall'),
('Hostel Block B',      'Male hostel block B common areas'),
('Admin Block',         'Administration offices and reception'),
('Science Building',    'Science departments and lecture rooms'),
('Bus Stop',            'University shuttle bus stop');
GO

-- REPORTS (16 records)
-- Statuses reflect current state; history table records transitions
INSERT INTO dbo.REPORTS (User_ID, Category_ID, Location_ID, Item_Name, Description, Report_Type, Report_Date, Status) VALUES
(2,  1, 1, 'Dell Laptop',          'Silver Dell Inspiron 15 laptop with a black sleeve, sticker on lid.',            'Lost',  '2026-02-10 09:30:00', 'Open'),
(3,  2, 1, 'Calculus Textbook',    'James Stewart Calculus book with name written on first page.',                    'Lost',  '2026-02-11 14:00:00', 'Claimed'),
(4,  3, 8, 'University ID Card',   'Student ID card for Usman Ahmed, department of CS.',                             'Lost',  '2026-02-12 10:00:00', 'Resolved'),
(5,  6, 3, 'Black Backpack',       'Black backpack containing notebooks and a water bottle.',                         'Lost',  '2026-02-13 13:20:00', 'Open'),
(6,  7, 5, 'Car Keys',             'Toyota car key with a blue keychain.',                                           'Lost',  '2026-02-14 17:45:00', 'Closed'),
(7,  5, 2, 'Prescription Glasses', 'Black frame prescription glasses in a brown case.',                              'Lost',  '2026-02-15 11:10:00', 'Open'),
(8,  4, 4, 'Blue Hoodie',          'Navy blue hoodie, size M, Nike logo on front.',                                  'Lost',  '2026-02-16 16:30:00', 'Open'),
(9,  1, 3, 'Samsung Phone',        'Samsung Galaxy A52, black case, cracked screen protector.',                       'Found', '2026-02-10 15:00:00', 'Claimed'),
(10, 2, 9, 'Physics Notebook',     'Green notebook labeled Physics-II with lecture notes.',                           'Found', '2026-02-11 12:00:00', 'Open'),
(2,  3, 6, 'ID Card Found',        'Found a university ID card near auditorium entrance.',                            'Found', '2026-02-12 18:00:00', 'Resolved'),
(3,  8, 8, 'Document Folder',      'Transparent folder with printed internship documents.',                            'Found', '2026-02-13 09:45:00', 'Open'),
(4,  5, 1, 'Wrist Watch',          'Silver Casio wrist watch found on library table.',                               'Found', '2026-02-14 10:30:00', 'Open'),
(5,  9, 4, 'Cricket Bat',          'CA cricket bat with red grip, found near sports ground bench.',                   'Found', '2026-02-15 18:10:00', 'Claimed'),
(6,  10,10,'Water Bottle',         'Steel water bottle with university sticker.',                                    'Found', '2026-02-16 08:20:00', 'Closed'),
(7,  1, 2, 'USB Flash Drive',      '16GB SanDisk USB drive, black and red.',                                         'Found', '2026-02-17 13:50:00', 'Open'),
(8,  6, 7, 'Laptop Bag',           'Grey laptop bag found in hostel common room, contains charger.',                   'Lost',  '2026-02-18 20:00:00', 'Open');
GO

-- CLAIMS (15 records)
INSERT INTO dbo.CLAIMS (Report_ID, User_ID, Claim_Date, Claim_Description, Claim_Status) VALUES
(2,  4,  '2026-02-12 09:00:00', 'I lost a similar calculus book; my name and roll number are on the first page.', 'Approved'),
(3,  4,  '2026-02-12 11:00:00', 'This is my ID card. I can verify student number and photo.',                     'Approved'),
(8,  2,  '2026-02-11 10:00:00', 'I lost my Samsung A52 near cafeteria; lock screen photo is my cat.',              'Approved'),
(10, 9,  '2026-02-13 09:00:00', 'This is my student card, lost after event at auditorium.',                       'Approved'),
(13, 8,  '2026-02-16 09:30:00', 'I left my CA bat near the bench after practice; red grip and tape mark.',        'Approved'),
(1,  5,  '2026-02-11 12:00:00', 'I think this is my Dell laptop; I can provide serial number.',                   'Pending'),
(4,  6,  '2026-02-14 08:30:00', 'My black backpack has similar notebooks; I can identify contents.',               'Pending'),
(7,  3,  '2026-02-17 10:15:00', 'I lost a blue Nike hoodie in sports ground yesterday.',                          'Pending'),
(9,  7,  '2026-02-12 13:00:00', 'The physics notebook may be mine; I wrote my name inside back cover.',           'Pending'),
(11, 10, '2026-02-14 11:45:00', 'I lost a document folder with internship papers near admin block.',               'Pending'),
(12, 2,  '2026-02-15 09:20:00', 'The Casio watch looks like mine; I can describe the engraving on back.',         'Pending'),
(15, 3,  '2026-02-18 10:00:00', 'I lost a 16GB SanDisk USB in computer lab; it has my project files.',            'Pending'),
(16, 9,  '2026-02-19 08:00:00', 'Grey laptop bag might be mine; charger brand is HP.',                            'Pending'),
(6,  10, '2026-02-15 12:00:00', 'I found keys but they were not mine; submitting to close confusion.',            'Rejected'),
(14, 2,  '2026-02-17 07:30:00', 'Bottle looked similar but sticker is different.',                                'Rejected');
GO

-- REPORT_PHOTOS (15 records)
INSERT INTO dbo.REPORT_PHOTOS (Report_ID, Photo_Path) VALUES
(1,  '/uploads/reports/report_1_dell_laptop.jpg'),
(1,  '/uploads/reports/report_1_dell_laptop_2.jpg'),
(2,  '/uploads/reports/report_2_calculus_book.jpg'),
(3,  '/uploads/reports/report_3_id_card.jpg'),
(4,  '/uploads/reports/report_4_backpack.jpg'),
(5,  '/uploads/reports/report_5_car_keys.jpg'),
(6,  '/uploads/reports/report_6_glasses.jpg'),
(7,  '/uploads/reports/report_7_hoodie.jpg'),
(8,  '/uploads/reports/report_8_samsung_phone.jpg'),
(9,  '/uploads/reports/report_9_physics_notebook.jpg'),
(10, '/uploads/reports/report_10_found_id.jpg'),
(11, '/uploads/reports/report_11_documents.jpg'),
(12, '/uploads/reports/report_12_watch.jpg'),
(13, '/uploads/reports/report_13_cricket_bat.jpg'),
(16, '/uploads/reports/report_16_laptop_bag.jpg');
GO

-- STATUS_HISTORY (18 records)
INSERT INTO dbo.STATUS_HISTORY (Report_ID, Old_Status, New_Status, Changed_At) VALUES
(1,  NULL,      'Open',     '2026-02-10 09:30:00'),
(2,  NULL,      'Open',     '2026-02-11 14:00:00'),
(2,  'Open',    'Claimed',  '2026-02-12 09:30:00'),
(3,  NULL,      'Open',     '2026-02-12 10:00:00'),
(3,  'Open',    'Claimed',  '2026-02-12 11:30:00'),
(3,  'Claimed', 'Resolved', '2026-02-13 10:00:00'),
(4,  NULL,      'Open',     '2026-02-13 13:20:00'),
(5,  NULL,      'Open',     '2026-02-14 17:45:00'),
(5,  'Open',    'Closed',   '2026-02-16 09:00:00'),
(6,  NULL,      'Open',     '2026-02-15 11:10:00'),
(7,  NULL,      'Open',     '2026-02-16 16:30:00'),
(8,  NULL,      'Open',     '2026-02-10 15:00:00'),
(8,  'Open',    'Claimed',  '2026-02-11 10:30:00'),
(9,  NULL,      'Open',     '2026-02-11 12:00:00'),
(10, NULL,      'Open',     '2026-02-12 18:00:00'),
(10, 'Open',    'Resolved', '2026-02-13 09:30:00'),
(13, NULL,      'Open',     '2026-02-15 18:10:00'),
(13, 'Open',    'Claimed',  '2026-02-16 10:00:00');
GO
-- Additional initial status history entries for completeness
INSERT INTO dbo.STATUS_HISTORY (Report_ID, Old_Status, New_Status, Changed_At) VALUES
(11, NULL, 'Open',   '2026-02-13 09:45:00'),
(12, NULL, 'Open',   '2026-02-14 10:30:00'),
(14, NULL, 'Open',   '2026-02-16 08:20:00'),
(14, 'Open', 'Closed','2026-02-17 08:00:00'),
(15, NULL, 'Open',   '2026-02-17 13:50:00'),
(16, NULL, 'Open',   '2026-02-18 20:00:00');
GO

SELECT * FROM dbo.CLAIMS;
