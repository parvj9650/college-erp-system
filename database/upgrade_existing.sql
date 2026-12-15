-- Upgrades a database made with the first version of this project.
-- Run it once. Take a backup first:
--   mysqldump -u root -p collegeerp > collegeerp_backup.sql
--
-- Your users, courses, enrollments and grades are all kept. Old plain-text
-- passwords keep working: each one is replaced by a BCrypt hash the first time
-- that user logs in.

USE `collegeerp`;

-- 1. Columns used to lock an account after too many wrong passwords.
ALTER TABLE `users_auth`
  ADD COLUMN `failed_attempts` int NOT NULL DEFAULT 0,
  ADD COLUMN `locked_until` timestamp NULL DEFAULT NULL;

-- 2. One enrollment and one grade per student per course.
-- If this fails with "Duplicate entry", find the repeated rows with:
--   SELECT student_id, course_id, COUNT(*) FROM enrollments
--   GROUP BY student_id, course_id HAVING COUNT(*) > 1;
-- (same query for grades), delete the extra ones, and run the failed line again.
ALTER TABLE `enrollments`
  ADD UNIQUE KEY `one_enrollment_per_course` (`student_id`, `course_id`);
ALTER TABLE `grades`
  ADD UNIQUE KEY `one_grade_per_course` (`student_id`, `course_id`);

-- 3. The old version could get the seat count wrong, so count it again.
UPDATE `courses`
SET `enrolled` = (SELECT COUNT(*) FROM `enrollments` WHERE `enrollments`.`course_id` = `courses`.`course_id`)
WHERE `course_id` > 0;

INSERT IGNORE INTO `maintenance_settings` (`id`, `is_maintenance`) VALUES (1, 0);
