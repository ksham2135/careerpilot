-- Seed Data for CareerPilot Application

-- Insert Skills
INSERT INTO skills (id, name, category, description) VALUES
(1, 'Java', 'Programming', 'Core Java programming language'),
(2, 'Spring Boot', 'Framework', 'Java-based framework for building applications'),
(3, 'MySQL', 'Database', 'Relational database management system'),
(4, 'React', 'Frontend', 'JavaScript library for building user interfaces'),
(5, 'HTML/CSS', 'Frontend', 'Web markup and styling'),
(6, 'JavaScript', 'Programming', 'Programming language for web development'),
(7, 'Git', 'Tools', 'Version control system'),
(8, 'REST APIs', 'Backend', 'RESTful web service design'),
(9, 'Docker', 'DevOps', 'Containerization platform'),
(10, 'AWS', 'Cloud', 'Amazon Web Services cloud platform'),
(11, 'MongoDB', 'Database', 'NoSQL database'),
(12, 'Node.js', 'Backend', 'JavaScript runtime for server-side development'),
(13, 'Python', 'Programming', 'High-level programming language'),
(14, 'Machine Learning', 'AI/ML', 'AI and machine learning concepts'),
(15, 'Communication', 'Soft Skills', 'Effective communication skills'),
(16, 'Problem Solving', 'Soft Skills', 'Analytical and problem-solving abilities'),
(17, 'Teamwork', 'Soft Skills', 'Collaboration and team skills');

-- Insert Job Roles
INSERT INTO job_roles (id, role_name, description, experience_required) VALUES
(1, 'Backend Developer', 'Develops server-side applications and APIs', 0),
(2, 'Full Stack Developer', 'Works on both frontend and backend development', 1),
(3, 'Frontend Developer', 'Develops user-facing web applications', 0),
(4, 'DevOps Engineer', 'Manages infrastructure and deployment pipelines', 2),
(5, 'Data Scientist', 'Analyzes data and builds ML models', 1);

-- Insert Job Role Skills for Backend Developer
INSERT INTO job_role_skills (job_role_id, skill_id, weight, required_level) VALUES
(1, 1, 10, 4),  -- Java: weight 10, required level 4
(1, 2, 9, 4),   -- Spring Boot: weight 9, required level 4
(1, 3, 8, 3),   -- MySQL: weight 8, required level 3
(1, 8, 7, 4),   -- REST APIs: weight 7, required level 4
(1, 7, 5, 3),   -- Git: weight 5, required level 3
(1, 15, 4, 3),  -- Communication: weight 4, required level 3
(1, 16, 5, 4);  -- Problem Solving: weight 5, required level 4

-- Insert Job Role Skills for Full Stack Developer
INSERT INTO job_role_skills (job_role_id, skill_id, weight, required_level) VALUES
(2, 1, 8, 4),   -- Java
(2, 2, 7, 4),   -- Spring Boot
(2, 3, 6, 3),   -- MySQL
(2, 4, 8, 4),   -- React
(2, 5, 6, 4),   -- HTML/CSS
(2, 6, 7, 4),   -- JavaScript
(2, 8, 7, 4),   -- REST APIs
(2, 7, 5, 3),   -- Git
(2, 15, 4, 3),  -- Communication
(2, 16, 5, 4),  -- Problem Solving
(2, 17, 4, 3);  -- Teamwork

-- Insert Job Role Skills for Frontend Developer
INSERT INTO job_role_skills (job_role_id, skill_id, weight, required_level) VALUES
(3, 4, 10, 5),  -- React
(3, 5, 9, 5),   -- HTML/CSS
(3, 6, 9, 5),   -- JavaScript
(3, 7, 5, 3),   -- Git
(3, 15, 5, 3),  -- Communication
(3, 16, 5, 4);  -- Problem Solving

-- Insert Job Role Skills for DevOps Engineer
INSERT INTO job_role_skills (job_role_id, skill_id, weight, required_level) VALUES
(4, 9, 10, 5),  -- Docker
(4, 10, 9, 4),  -- AWS
(4, 7, 8, 4),   -- Git
(4, 1, 5, 3),   -- Java
(4, 12, 5, 3),  -- Node.js
(4, 16, 6, 4),  -- Problem Solving
(4, 17, 5, 3);  -- Teamwork

-- Insert Job Role Skills for Data Scientist
INSERT INTO job_role_skills (job_role_id, skill_id, weight, required_level) VALUES
(5, 13, 10, 5), -- Python
(5, 14, 10, 5), -- Machine Learning
(5, 3, 6, 3),   -- MySQL or databases
(5, 11, 5, 3),  -- MongoDB
(5, 16, 7, 5),  -- Problem Solving
(5, 15, 4, 3);  -- Communication

-- Insert Sample Users
INSERT INTO users (id, name, email, password, role, created_at, updated_at) VALUES
(1, 'Admin User', 'admin@careerpilot.com', '$2a$12$LQv3c1yqBWVHxkd0LHAkCOYz6TtxMQJqhN8/LewY5GyYVxKWPNBpO', 'ADMIN', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
(2, 'John Doe', 'john@example.com', '$2a$12$LQv3c1yqBWVHxkd0LHAkCOYz6TtxMQJqhN8/LewY5GyYVxKWPNBpO', 'USER', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP);
-- Password for both: password123

-- Insert Sample User Skills for John Doe
INSERT INTO user_skills (user_id, skill_id, proficiency_level) VALUES
(2, 1, 3),  -- Java: level 3
(2, 2, 2),  -- Spring Boot: level 2
(2, 3, 3),  -- MySQL: level 3
(2, 5, 4),  -- HTML/CSS: level 4
(2, 6, 3),  -- JavaScript: level 3
(2, 7, 3);  -- Git: level 3
