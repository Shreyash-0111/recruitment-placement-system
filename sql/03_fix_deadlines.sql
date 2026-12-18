USE rpms_db;
-- Push open-job deadlines into the future so eligibility tests work
UPDATE jobs
SET application_deadline = DATE_ADD(CURDATE(), INTERVAL 60 DAY),
    posted_date = LEAST(posted_date, CURDATE())
WHERE status = 'OPEN';