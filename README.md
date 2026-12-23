# Lost & Found Management System

A university DBMS semester project built with **Java Swing + Microsoft SQL Server + JDBC**.

## Features
- User registration and login (SHA-256 password hashing)
- Role-based access (User/Admin)
- Report lost/found items
- Browse/search/filter reports
- Submit and track ownership claims
- Admin management (users, categories, locations, reports, claims)
- Dashboard statistics from live SQL Server data
- JDBC transaction for claim approval (commit/rollback)

## Tech Stack
- Java (Swing/AWT)
- Microsoft SQL Server
- JDBC (Microsoft SQL Server JDBC Driver)
- No Maven, No Gradle

## Project Structure
```text
LostAndFound/
├── lib/                        # put mssql-jdbc.jar here
├── src/
│   ├── database/DBConnection.java
│   ├── models/
│   ├── dao/
│   ├── gui/
│   └── Main.java
├── database/
│   ├── Database.sql
│   └── SQL_Queries.sql
├── documentation/
│   ├── docs.md
│   ├── DESIGN_STAGE1.md
│   └── ERD.mmd
└── README.md
```

## Prerequisites (Kali Linux)
- JDK installed (`java -version`, `javac -version`)
- Microsoft SQL Server running (local or remote)
- Microsoft SQL Server JDBC Driver JAR

## 1) Configure Microsoft SQL Server (Kali Linux)
If SQL Server is already installed, make sure the service is running:

```bash
sudo systemctl status mssql-server
sudo systemctl start mssql-server
```

Make sure SQL Server listens on TCP port 1433 (default). If needed, enable TCP:

```bash
sudo /opt/mssql/bin/mssql-conf set network.tcpport 1433
sudo systemctl restart mssql-server
```

You can test connectivity with `sqlcmd` (if installed):

```bash
sqlcmd -S localhost -U sa -P 'YourPassword123'
```

## 2) Configure JDBC Driver (Kali Linux)
1. Download the Microsoft SQL Server JDBC driver (JAR) from Microsoft:
   - https://learn.microsoft.com/sql/connect/jdbc/download-microsoft-jdbc-driver-for-sql-server
2. Extract the downloaded archive.
3. Copy the JAR into the project `lib/` folder and rename/copy as:

```bash
mkdir -p lib
cp /path/to/sqljdbc_*/enu/jars/mssql-jdbc-*.jre11.jar lib/mssql-jdbc.jar
```

> Use the JAR that matches your JDK (for JDK 11+ use the `.jre11` jar; for JDK 17/21 it also works).

## 3) Create Database and Sample Data
Run the SQL script against SQL Server.

### Option A: sqlcmd
```bash
sqlcmd -S localhost -U sa -P 'YourPassword123' -i database/Database.sql
```

### Option B: Azure Data Studio / SSMS
Open `database/Database.sql` and execute it.

This creates `LostAndFoundDB`, tables, views, index, and sample data.

## 4) Set Environment Variables
The application reads DB credentials from environment variables (no hardcoded password).

```bash
export DB_URL="jdbc:sqlserver://localhost:1433;databaseName=LostAndFoundDB;encrypt=true;trustServerCertificate=true;"
export DB_USER="sa"
export DB_PASSWORD="YourPassword123"
```

## 5) Compile (No Maven/Gradle)
From the `LostAndFound` project directory:

```bash
mkdir -p out
javac -d out $(find src -name "*.java")
```

## 6) Run
```bash
java -cp "out:lib/mssql-jdbc.jar" Main
```

## Demo Accounts (from sample data)
- Admin: `admin@university.edu` / `admin123`
- User: `ali.raza@university.edu` / `password123`

## SQL Queries
The required 20+ DBMS queries are in:
- `database/SQL_Queries.sql`

Run them after `Database.sql`.

## Notes
- If login fails with a connection error, verify SQL Server is running and `DB_USER/DB_PASSWORD/DB_URL` are correct.
- The JDBC URL uses `encrypt=true;trustServerCertificate=true;` for local development convenience on Kali Linux.
- No external frameworks/libraries are used besides the SQL Server JDBC driver.
