USE LostAndFoundDB;
GO

SELECT Report_ID, Item_Name, Report_Type, Report_Date, Status
FROM dbo.REPORTS
WHERE Report_Type = 'Lost' AND Status = 'Open'
ORDER BY Report_Date DESC;
GO

SELECT
    r.Report_ID,
    r.Item_Name,
    r.Report_Type,
    r.Status,
    r.Report_Date,
    u.Name AS Reporter_Name,
    c.Category_Name,
    l.Location_Name
FROM dbo.REPORTS r
INNER JOIN dbo.USERS u      ON r.User_ID = u.User_ID
INNER JOIN dbo.CATEGORIES c ON r.Category_ID = c.Category_ID
INNER JOIN dbo.LOCATIONS l  ON r.Location_ID = l.Location_ID
ORDER BY r.Report_Date DESC;
GO

SELECT
    r.Report_ID,
    r.Item_Name,
    r.Status,
    COUNT(cl.Claim_ID) AS Total_Claims
FROM dbo.REPORTS r
LEFT JOIN dbo.CLAIMS cl ON r.Report_ID = cl.Report_ID
GROUP BY r.Report_ID, r.Item_Name, r.Status
ORDER BY Total_Claims DESC, r.Report_ID;
GO

SELECT
    c.Category_ID,
    c.Category_Name,
    r.Report_ID,
    r.Item_Name,
    r.Report_Type
FROM dbo.REPORTS r
RIGHT JOIN dbo.CATEGORIES c ON r.Category_ID = c.Category_ID
ORDER BY c.Category_Name, r.Report_ID;
GO

SELECT DISTINCT
    u.User_ID,
    u.Name,
    u.Email
FROM dbo.REPORTS r1
INNER JOIN dbo.REPORTS r2
    ON r1.User_ID = r2.User_ID
   AND r1.Report_Type = 'Lost'
   AND r2.Report_Type = 'Found'
INNER JOIN dbo.USERS u ON u.User_ID = r1.User_ID;
GO

/* =========================================================
   Q6 (Aggregate COUNT): Dashboard counts.
   Demonstrates: COUNT aggregate function
   ========================================================= */
SELECT
    COUNT(*) AS Total_Reports,
    COUNT(CASE WHEN Report_Type = 'Lost' THEN 1 END)  AS Total_Lost_Reports,
    COUNT(CASE WHEN Report_Type = 'Found' THEN 1 END) AS Total_Found_Reports,
    COUNT(CASE WHEN Status = 'Open' THEN 1 END)       AS Open_Reports,
    COUNT(CASE WHEN Status = 'Resolved' THEN 1 END)   AS Resolved_Reports
FROM dbo.REPORTS;
GO

/* =========================================================
   Q7 (Aggregates SUM/AVG/MIN/MAX): Claim statistics.
   Demonstrates: COUNT, SUM, AVG, MIN, MAX
   ========================================================= */
SELECT
    COUNT(*) AS Total_Claims,
    SUM(CASE WHEN Claim_Status = 'Pending' THEN 1 ELSE 0 END)  AS Pending_Claims,
    SUM(CASE WHEN Claim_Status = 'Approved' THEN 1 ELSE 0 END) AS Approved_Claims,
    AVG(CAST(Claim_ID AS DECIMAL(10,2))) AS Avg_Claim_ID_Demo,
    MIN(Claim_Date) AS First_Claim_Date,
    MAX(Claim_Date) AS Latest_Claim_Date
FROM dbo.CLAIMS;
GO

/* =========================================================
   Q8 (GROUP BY): Number of reports by category.
   Demonstrates: GROUP BY, COUNT, ORDER BY
   ========================================================= */
SELECT
    c.Category_Name,
    COUNT(r.Report_ID) AS Report_Count
FROM dbo.CATEGORIES c
LEFT JOIN dbo.REPORTS r ON c.Category_ID = r.Category_ID
GROUP BY c.Category_Name
ORDER BY Report_Count DESC, c.Category_Name;
GO

/* =========================================================
   Q9 (GROUP BY + HAVING): Locations with more than 1 report.
   Demonstrates: GROUP BY, HAVING
   ========================================================= */
SELECT
    l.Location_Name,
    COUNT(r.Report_ID) AS Report_Count
FROM dbo.LOCATIONS l
INNER JOIN dbo.REPORTS r ON l.Location_ID = r.Location_ID
GROUP BY l.Location_Name
HAVING COUNT(r.Report_ID) > 1
ORDER BY Report_Count DESC;
GO

/* =========================================================
   Q10 (Subquery 1): Reports that have no claims.
   Demonstrates: subquery with NOT IN
   ========================================================= */
SELECT Report_ID, Item_Name, Report_Type, Status, Report_Date
FROM dbo.REPORTS
WHERE Report_ID NOT IN (SELECT Report_ID FROM dbo.CLAIMS)
ORDER BY Report_Date DESC;
GO

/* =========================================================
   Q11 (Subquery 2): Users who have submitted at least one claim.
   Demonstrates: subquery with IN
   ========================================================= */
SELECT User_ID, Name, Email, Role
FROM dbo.USERS
WHERE User_ID IN (SELECT DISTINCT User_ID FROM dbo.CLAIMS)
ORDER BY Name;
GO

/* =========================================================
   Q12 (Subquery 3): Categories with above-average report counts.
   Demonstrates: nested subquery + GROUP BY + HAVING
   ========================================================= */
SELECT
    c.Category_Name,
    COUNT(r.Report_ID) AS Report_Count
FROM dbo.CATEGORIES c
INNER JOIN dbo.REPORTS r ON c.Category_ID = r.Category_ID
GROUP BY c.Category_Name
HAVING COUNT(r.Report_ID) > (
    SELECT AVG(CategoryReportCount * 1.0)
    FROM (
        SELECT COUNT(*) AS CategoryReportCount
        FROM dbo.REPORTS
        GROUP BY Category_ID
    ) AS CategoryCounts
)
ORDER BY Report_Count DESC;
GO

/* =========================================================
   Q13 (View): Query report details view for open found items.
   Demonstrates: VIEW usage
   ========================================================= */
SELECT *
FROM dbo.vw_ReportDetails
WHERE Report_Type = 'Found' AND Status = 'Open'
ORDER BY Report_Date DESC;
GO

/* =========================================================
   Q14 (View): Pending claims summary using vw_ClaimSummary.
   Demonstrates: VIEW usage + filtering
   ========================================================= */
SELECT
    Claim_ID,
    Claim_Date,
    Claimant_Name,
    Item_Name,
    Report_Type,
    Report_Status,
    Claim_Description
FROM dbo.vw_ClaimSummary
WHERE Claim_Status = 'Pending'
ORDER BY Claim_Date DESC;
GO

/* =========================================================
   Q15 (Search/Filter): Search reports by keyword and filter by type.
   Demonstrates: LIKE, parameters pattern
   ========================================================= */
DECLARE @Search NVARCHAR(100) = '%laptop%';
DECLARE @Type   NVARCHAR(10)  = 'Lost';

SELECT
    r.Report_ID,
    r.Item_Name,
    r.Description,
    r.Report_Type,
    r.Status,
    c.Category_Name,
    l.Location_Name
FROM dbo.REPORTS r
INNER JOIN dbo.CATEGORIES c ON r.Category_ID = c.Category_ID
INNER JOIN dbo.LOCATIONS l  ON r.Location_ID = l.Location_ID
WHERE r.Report_Type = @Type
  AND (r.Item_Name LIKE @Search OR r.Description LIKE @Search)
ORDER BY r.Report_Date DESC;
GO

/* =========================================================
   Q16 (DML INSERT): Add a new location.
   Demonstrates: INSERT
   ========================================================= */
INSERT INTO dbo.LOCATIONS (Location_Name, Description)
VALUES ('Engineering Block', 'Engineering department classrooms and labs');
GO

/* =========================================================
   Q17 (DML UPDATE): Mark a specific open report as closed (admin action).
   Demonstrates: UPDATE
   ========================================================= */
UPDATE dbo.REPORTS
SET Status = 'Closed'
WHERE Report_ID = 16 AND Status = 'Open';
GO

/* =========================================================
   Q18 (DML DELETE): Delete a photo record (example safe delete).
   Demonstrates: DELETE
   Note: In practice delete dependent rows in valid order.
   ========================================================= */
DELETE FROM dbo.REPORT_PHOTOS
WHERE Photo_ID = 15;
GO

/* =========================================================
   Q19 (Transaction COMMIT/ROLLBACK): Approve a claim safely.
   Demonstrates: BEGIN TRANSACTION, COMMIT, ROLLBACK, error handling
   Business rule:
     - claim must be Pending
     - approve claim
     - mark report as Claimed
     - log status history
   ========================================================= */
DECLARE @ClaimID INT = 6; -- pending claim for report 1
DECLARE @ReportID INT;
DECLARE @OldStatus NVARCHAR(10);

BEGIN TRY
    BEGIN TRANSACTION;

    SELECT @ReportID = c.Report_ID, @OldStatus = r.Status
    FROM dbo.CLAIMS c
    INNER JOIN dbo.REPORTS r ON r.Report_ID = c.Report_ID
    WHERE c.Claim_ID = @ClaimID AND c.Claim_Status = 'Pending';

    IF @ReportID IS NULL
    BEGIN
        RAISERROR('Claim is not pending or does not exist.', 16, 1);
    END

    UPDATE dbo.CLAIMS
    SET Claim_Status = 'Approved'
    WHERE Claim_ID = @ClaimID;

    UPDATE dbo.REPORTS
    SET Status = 'Claimed'
    WHERE Report_ID = @ReportID;

    INSERT INTO dbo.STATUS_HISTORY (Report_ID, Old_Status, New_Status, Changed_At)
    VALUES (@ReportID, @OldStatus, 'Claimed', SYSDATETIME());

    COMMIT TRANSACTION;
    PRINT 'Claim approved and report updated successfully.';
END TRY
BEGIN CATCH
    IF @@TRANCOUNT > 0
        ROLLBACK TRANSACTION;

    PRINT 'Transaction failed. All changes rolled back.';
    PRINT ERROR_MESSAGE();
END CATCH;
GO

/* =========================================================
   Q20 (Audit / JOIN): Show status change history for reports.
   Demonstrates: JOIN, ORDER BY (audit trail)
   ========================================================= */
SELECT
    sh.History_ID,
    sh.Report_ID,
    r.Item_Name,
    sh.Old_Status,
    sh.New_Status,
    sh.Changed_At
FROM dbo.STATUS_HISTORY sh
INNER JOIN dbo.REPORTS r ON sh.Report_ID = r.Report_ID
ORDER BY sh.Changed_At DESC, sh.History_ID DESC;
GO

/* =========================================================
   Q21 (Bonus): Reports per user with report type breakdown.
   Demonstrates: GROUP BY with conditional aggregation
   ========================================================= */
SELECT
    u.User_ID,
    u.Name,
    COUNT(r.Report_ID) AS Total_Reports,
    SUM(CASE WHEN r.Report_Type = 'Lost' THEN 1 ELSE 0 END) AS Lost_Reports,
    SUM(CASE WHEN r.Report_Type = 'Found' THEN 1 ELSE 0 END) AS Found_Reports
FROM dbo.USERS u
LEFT JOIN dbo.REPORTS r ON u.User_ID = r.User_ID
GROUP BY u.User_ID, u.Name
ORDER BY Total_Reports DESC, u.Name;
GO
