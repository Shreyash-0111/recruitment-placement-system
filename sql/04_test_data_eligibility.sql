-- =====================================================
-- File: sql/04_test_data_eligibility.sql
-- Test candidates and jobs to exercise all 7 eligibility checks.
-- Run AFTER 01, 02 and 03. Safe to run once; the cleanup block is at the bottom.
-- Deadlines use CURDATE(), so this works on any day.
-- =====================================================
USE rpms_db;

INSERT INTO candidates (candidate_code, full_name, email, mobile, qualification, passing_year, percentage,
                        backlog_count, primary_technology, profile_status, placement_status) VALUES
('CAN-T-0001','Tina Ok',       't1@test.com','9000100001','BE',2026,70,0,'Java','ACTIVE',  'NOT_PLACED'),  -- passes everything
('CAN-T-0002','Larry Low',     't2@test.com','9000100002','BE',2026,50,0,'Java','ACTIVE',  'NOT_PLACED'),  -- percentage too low
('CAN-T-0003','Yash Year',     't3@test.com','9000100003','BE',2023,70,0,'Java','ACTIVE',  'NOT_PLACED'),  -- wrong passing year
('CAN-T-0004','Bobby Backlog', 't4@test.com','9000100004','BE',2026,70,3,'Java','ACTIVE',  'NOT_PLACED'),  -- too many backlogs
('CAN-T-0005','Multi Fail',    't5@test.com','9000100005','BE',2022,40,5,'Java','ACTIVE',  'NOT_PLACED'),  -- fails 3 checks
('CAN-T-0006','Inactive Ian',  't6@test.com','9000100006','BE',2026,70,0,'Java','INACTIVE','NOT_PLACED');  -- inactive

INSERT INTO jobs (job_code, company_id, job_title, employment_type, location, openings, min_package_lpa,
                  max_package_lpa, min_percentage, min_passing_year, max_passing_year, max_backlogs,
                  posted_date, application_deadline, status, created_by) VALUES
('JOB-T-001',1,'Test Open Job',   'FULL_TIME','Pune',3,4,6,60,2025,2026,1,CURDATE(),                       DATE_ADD(CURDATE(),INTERVAL 30 DAY),'OPEN',  1),
('JOB-T-002',1,'Test Closed Job', 'FULL_TIME','Pune',3,4,6,60,2025,2026,1,CURDATE(),                       DATE_ADD(CURDATE(),INTERVAL 30 DAY),'CLOSED',1),
('JOB-T-003',1,'Test Expired Job','FULL_TIME','Pune',3,4,6,60,2025,2026,1,DATE_SUB(CURDATE(),INTERVAL 20 DAY),DATE_SUB(CURDATE(),INTERVAL 5 DAY),'OPEN',  1);

-- ------------------- CLEANUP (run when you finish testing) -------------------
-- DELETE FROM application_history WHERE application_id IN
--     (SELECT application_id FROM applications WHERE candidate_id IN
--         (SELECT candidate_id FROM candidates WHERE candidate_code LIKE 'CAN-T-%'));
-- DELETE FROM applications WHERE candidate_id IN
--     (SELECT candidate_id FROM candidates WHERE candidate_code LIKE 'CAN-T-%');
-- DELETE FROM candidates WHERE candidate_code LIKE 'CAN-T-%';
-- DELETE FROM jobs WHERE job_code LIKE 'JOB-T-%';
