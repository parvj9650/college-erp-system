-- Demo data for trying the app out. All the people are made up.
-- Run it once, on a new database, after schema.sql.
--
-- Demo logins (username / password):
--   admin1   / admin123
--   faculty1 / faculty123     faculty2 / faculty123
--   student1 / student123     student2 / student123
--
-- These passwords are public. Before using the app for real, log in as admin1,
-- change its password, and delete the other demo accounts in Manage Users.

USE `collegeerp`;

INSERT INTO `users_auth` (`id`, `username`, `password_hash`, `role`) VALUES
(1, 'admin1', '$2a$12$H2WLkRjxqEpzlpsknkPniuyVbZqRKMuyztTAiX0IsSm0utC6Bz8vy', 'Admin'),
(2, 'student1', '$2a$12$Z2pOUBGphc3gtJK60aUV1ebkRkWzTympCekH2Znr0j5sDOBW1Ggne', 'Student'),
(3, 'faculty1', '$2a$12$cOhy5M8dDcMo9QAmp6Gub.cbCbFlQWmI0mx9q8IKqJ0cEkpDZJkF.', 'Faculty'),
(4, 'student2', '$2a$12$54ceGvMwrKoUynZw19CBZOUEvlf65fb3xpSnF4hrfIOdnNkReDc2u', 'Student'),
(5, 'faculty2', '$2a$12$8st/Ccuzlal6TD6pAsa5KOIIhnjwQNbrcyg2GnFPW7qbD7gOJ7HXi', 'Faculty');

INSERT INTO `faculty` (`faculty_id`, `emp_id`, `name`, `department`, `email`, `phone`, `user_id`) VALUES
(1, 'F001', 'Dr. Meera Rao', 'CSE', 'meera.rao@example.com', '0000000001', 3),
(2, 'F002', 'Dr. Arun Nair', 'Mathematics', 'arun.nair@example.com', '0000000002', 5);

INSERT INTO `students` (`student_id`, `roll_no`, `name`, `program`, `year`, `email`, `phone`, `user_id`) VALUES
(1, '2024001', 'Asha Verma', 'B.Tech', 2, 'asha.verma@example.com', '0000000003', 2),
(2, '2024002', 'Rohan Das', 'B.Tech', 2, 'rohan.das@example.com', '0000000004', 4);

INSERT INTO `courses` (`course_id`, `course_code`, `course_name`, `credits`, `faculty_id`, `capacity`, `enrolled`) VALUES
(1, 'CSE101', 'Introduction to Programming', 4, 1, 60, 2),
(2, 'CSE201', 'Data Structures', 4, 1, 60, 2),
(3, 'CSE205', 'Computer Networks', 4, 1, 60, 0),
(4, 'MTH101', 'Calculus and Linear Algebra', 4, 2, 60, 1),
(5, 'MTH203', 'Probability and Statistics', 4, 2, 60, 0),
(6, 'ECE102', 'Digital Logic Design', 4, NULL, 40, 0),
(7, 'HSS101', 'Introduction to Psychology', 3, NULL, 80, 0);

-- ECE102 overlaps CSE201 on Tuesday, so the time table check can be tried out.
INSERT INTO `courses_schedule` (`schedule_id`, `course_id`, `day`, `start_time`, `end_time`, `room`) VALUES
(1, 1, 'Monday', '11:00:00', '12:30:00', 'B-201'),
(2, 1, 'Thursday', '11:00:00', '12:30:00', 'B-201'),
(3, 2, 'Tuesday', '09:00:00', '10:30:00', 'C-105'),
(4, 2, 'Friday', '09:00:00', '10:30:00', 'C-105'),
(5, 3, 'Wednesday', '14:00:00', '15:30:00', 'A-202'),
(6, 4, 'Monday', '09:00:00', '10:30:00', 'C-201'),
(7, 4, 'Wednesday', '09:00:00', '10:30:00', 'C-201'),
(8, 5, 'Thursday', '14:00:00', '15:30:00', 'C-201'),
(9, 6, 'Tuesday', '10:00:00', '11:30:00', 'D-110'),
(10, 7, 'Friday', '11:00:00', '12:30:00', 'A-101');

INSERT INTO `enrollments` (`enrollment_id`, `student_id`, `course_id`) VALUES
(1, 1, 1),
(2, 1, 2),
(3, 1, 4),
(4, 2, 1),
(5, 2, 2);

-- CSE101 is fully graded. CSE201 is still waiting for the end-semester marks.
INSERT INTO `grades` (`grade_id`, `student_id`, `course_id`, `quiz_marks`, `midterm_marks`, `endsem_marks`, `assignment_marks`, `total_marks`, `letter_grade`) VALUES
(1, 1, 1, 10, 28, 30, 28, 96, 'A'),
(2, 2, 1, 8, 22, 26, 25, 81, 'B'),
(3, 1, 2, 12, 26, NULL, 25, NULL, NULL);
