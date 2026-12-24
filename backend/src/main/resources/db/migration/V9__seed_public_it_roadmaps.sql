-- Official public IT roadmaps shown in the General Master catalog.
-- Every MasterTree belongs to a class, so the official roadmaps live in a
-- dedicated public "MasterForge Library" class. The library account uses "!"
-- as its password hash, which is not a valid BCrypt hash: nobody can log in as
-- this account, and no user is enrolled in the library class.

INSERT INTO app_users (name, last_name, username, email, password_hash)
VALUES ('MasterForge', 'Library', 'masterforge_library', 'library@masterforge.local', '!');

INSERT INTO learning_classes (owner_id, name, description, visibility, join_code)
SELECT id,
       'MasterForge Library',
       'Official public learning roadmaps curated by MasterForge for independent practice.',
       'PUBLIC',
       'MFQ7K2X9'
FROM app_users
WHERE email = 'library@masterforge.local';

INSERT INTO master_trees (class_id, creator_id, title, description, visibility)
SELECT lc.id,
       lc.owner_id,
       roadmap.title,
       roadmap.description,
       'PUBLIC'
FROM learning_classes lc
JOIN app_users u ON u.id = lc.owner_id AND u.email = 'library@masterforge.local'
CROSS JOIN (VALUES
    ('Modern Frontend Development',
     'Build accessible, responsive web interfaces, from semantic HTML and CSS to TypeScript and Angular components.'),
    ('Java Backend with Spring Boot',
     'Design and build secure REST APIs with Java, Spring Boot, PostgreSQL, and clean backend architecture.'),
    ('SQL & Data Foundations',
     'Model relational data and write reliable SQL queries for applications and analysis.'),
    ('DevOps & Containers',
     'Automate software delivery with Linux, Git, Docker, CI/CD pipelines, and reliable operations.'),
    ('Cybersecurity Essentials',
     'Understand how web systems are attacked and learn to protect applications with secure coding practices.')
) AS roadmap(title, description);

INSERT INTO skills (master_tree_id, title, description, difficulty, xp_reward, position, is_final_master_skill)
SELECT mt.id,
       skill.title,
       skill.description,
       skill.difficulty,
       skill.xp_reward,
       skill.position,
       skill.final_master
FROM master_trees mt
JOIN learning_classes lc ON lc.id = mt.class_id
JOIN app_users u ON u.id = lc.owner_id AND u.email = 'library@masterforge.local'
JOIN (VALUES
    ('Modern Frontend Development', 1, 'HTML & Semantic Structure',
     'Use semantic elements to structure pages that are readable and accessible.', 'BEGINNER', 30, FALSE),
    ('Modern Frontend Development', 2, 'CSS Layout & Responsive Design',
     'Create responsive layouts with Flexbox, CSS Grid, and media queries.', 'BEGINNER', 40, FALSE),
    ('Modern Frontend Development', 3, 'JavaScript Fundamentals',
     'Work with variables, functions, arrays, objects, and the DOM.', 'BEGINNER', 50, FALSE),
    ('Modern Frontend Development', 4, 'TypeScript & Angular Components',
     'Type JavaScript code and build reusable Angular components.', 'ADVANCED', 80, FALSE),
    ('Modern Frontend Development', 5, 'Frontend Mastery Capstone',
     'Combine structure, style, and Angular behavior into an accessible interface.', 'ADVANCED', 130, TRUE),

    ('Java Backend with Spring Boot', 1, 'Java Language Foundations',
     'Use Java types, control flow, methods, and exception handling.', 'BEGINNER', 40, FALSE),
    ('Java Backend with Spring Boot', 2, 'Object-Oriented Design & Collections',
     'Apply encapsulation, inheritance, polymorphism, and the Java collections framework.', 'BEGINNER', 50, FALSE),
    ('Java Backend with Spring Boot', 3, 'SQL & JPA Persistence',
     'Map entities to relational tables and persist data with Spring Data JPA.', 'INTERMEDIATE', 65, FALSE),
    ('Java Backend with Spring Boot', 4, 'REST APIs with Spring Boot',
     'Expose validated REST endpoints with controllers, services, and DTOs.', 'INTERMEDIATE', 75, FALSE),
    ('Java Backend with Spring Boot', 5, 'Backend Architecture Capstone',
     'Design a maintainable, secure Spring Boot service from API to database.', 'ADVANCED', 140, TRUE),

    ('SQL & Data Foundations', 1, 'Relational Data Modeling',
     'Translate real-world rules into normalized tables, keys, and constraints.', 'BEGINNER', 35, FALSE),
    ('SQL & Data Foundations', 2, 'SQL Queries & Filtering',
     'Retrieve and filter rows with SELECT, WHERE, and ORDER BY.', 'BEGINNER', 40, FALSE),
    ('SQL & Data Foundations', 3, 'Joins & Aggregations',
     'Combine tables and summarize results with joins and GROUP BY.', 'INTERMEDIATE', 55, FALSE),
    ('SQL & Data Foundations', 4, 'Indexes & Transactions',
     'Speed up queries safely and protect consistency with transactions.', 'ADVANCED', 70, FALSE),
    ('SQL & Data Foundations', 5, 'Data Analysis Capstone',
     'Answer a business question end to end with clean, reliable SQL.', 'ADVANCED', 130, TRUE),

    ('DevOps & Containers', 1, 'Linux Command Line Essentials',
     'Navigate files, inspect processes, and manage permissions in a Linux shell.', 'BEGINNER', 35, FALSE),
    ('DevOps & Containers', 2, 'Git Branching & Collaboration',
     'Use branches, merges, and pull requests to collaborate without losing work.', 'BEGINNER', 40, FALSE),
    ('DevOps & Containers', 3, 'Docker Images & Containers',
     'Package applications and their dependencies into reproducible containers.', 'INTERMEDIATE', 55, FALSE),
    ('DevOps & Containers', 4, 'CI/CD Pipelines',
     'Automate builds, tests, and deployments with continuous delivery pipelines.', 'INTERMEDIATE', 65, FALSE),
    ('DevOps & Containers', 5, 'DevOps Delivery Capstone',
     'Ship a containerized service with a complete build, test, and release workflow.', 'ADVANCED', 135, TRUE),

    ('Cybersecurity Essentials', 1, 'Networks & HTTP Foundations',
     'Understand TCP/IP, DNS, TLS, and how HTTP requests move across the web.', 'BEGINNER', 35, FALSE),
    ('Cybersecurity Essentials', 2, 'Authentication & Password Storage',
     'Choose secure session and password storage strategies.', 'BEGINNER', 45, FALSE),
    ('Cybersecurity Essentials', 3, 'Web Vulnerabilities & OWASP Top 10',
     'Recognize injection, broken access control, XSS, and other common risks.', 'INTERMEDIATE', 60, FALSE),
    ('Cybersecurity Essentials', 4, 'Secure Coding & Access Control',
     'Apply validation, output encoding, and least-privilege authorization.', 'ADVANCED', 70, FALSE),
    ('Cybersecurity Essentials', 5, 'Application Security Capstone',
     'Assess and harden a web application against realistic threats.', 'ADVANCED', 135, TRUE)
) AS skill(tree_title, position, title, description, difficulty, xp_reward, final_master)
    ON skill.tree_title = mt.title;

INSERT INTO skill_prerequisites (master_tree_id, skill_id, prerequisite_skill_id)
SELECT target.master_tree_id, target.id, prerequisite.id
FROM (VALUES
    ('Modern Frontend Development', 2, 1),
    ('Modern Frontend Development', 3, 1),
    ('Modern Frontend Development', 4, 2),
    ('Modern Frontend Development', 4, 3),
    ('Modern Frontend Development', 5, 4),

    ('Java Backend with Spring Boot', 2, 1),
    ('Java Backend with Spring Boot', 3, 2),
    ('Java Backend with Spring Boot', 4, 2),
    ('Java Backend with Spring Boot', 5, 3),
    ('Java Backend with Spring Boot', 5, 4),

    ('SQL & Data Foundations', 2, 1),
    ('SQL & Data Foundations', 3, 2),
    ('SQL & Data Foundations', 4, 3),
    ('SQL & Data Foundations', 5, 4),

    ('DevOps & Containers', 2, 1),
    ('DevOps & Containers', 3, 1),
    ('DevOps & Containers', 4, 2),
    ('DevOps & Containers', 4, 3),
    ('DevOps & Containers', 5, 4),

    ('Cybersecurity Essentials', 2, 1),
    ('Cybersecurity Essentials', 3, 1),
    ('Cybersecurity Essentials', 4, 2),
    ('Cybersecurity Essentials', 4, 3),
    ('Cybersecurity Essentials', 5, 4)
) AS link(tree_title, skill_position, prerequisite_position)
JOIN master_trees mt ON mt.title = link.tree_title
JOIN learning_classes lc ON lc.id = mt.class_id
JOIN app_users u ON u.id = lc.owner_id AND u.email = 'library@masterforge.local'
JOIN skills target ON target.master_tree_id = mt.id AND target.position = link.skill_position
JOIN skills prerequisite ON prerequisite.master_tree_id = mt.id AND prerequisite.position = link.prerequisite_position;

INSERT INTO badges (master_skill_id, name, description)
SELECT s.id, s.title, s.description
FROM skills s
JOIN master_trees mt ON mt.id = s.master_tree_id
JOIN learning_classes lc ON lc.id = mt.class_id
JOIN app_users u ON u.id = lc.owner_id AND u.email = 'library@masterforge.local'
WHERE s.is_final_master_skill = TRUE;

INSERT INTO quizzes (skill_id, title, description)
SELECT s.id,
       s.title || ' QCM',
       'Check your understanding of ' || s.title || '.'
FROM skills s
JOIN master_trees mt ON mt.id = s.master_tree_id
JOIN learning_classes lc ON lc.id = mt.class_id
JOIN app_users u ON u.id = lc.owner_id AND u.email = 'library@masterforge.local';

INSERT INTO questions (quiz_id, content, position)
SELECT q.id, question.content, 1
FROM quizzes q
JOIN skills s ON s.id = q.skill_id
JOIN master_trees mt ON mt.id = s.master_tree_id
JOIN learning_classes lc ON lc.id = mt.class_id
JOIN app_users u ON u.id = lc.owner_id AND u.email = 'library@masterforge.local'
JOIN (VALUES
    ('HTML & Semantic Structure',
     'Which HTML element represents the main navigation links of a page?'),
    ('CSS Layout & Responsive Design',
     'Which CSS layout module is designed for two-dimensional layouts with rows and columns?'),
    ('JavaScript Fundamentals',
     'Which keyword declares a block-scoped variable that cannot be reassigned?'),
    ('TypeScript & Angular Components',
     'Which Angular decorator lets a parent component pass data into a child component?'),
    ('Frontend Mastery Capstone',
     'Which Angular decorator lets a child component emit events to its parent?'),

    ('Java Language Foundations',
     'Which Java type is used for a sequence of characters?'),
    ('Object-Oriented Design & Collections',
     'Which Java collection does not allow duplicate elements?'),
    ('SQL & JPA Persistence',
     'Which JPA annotation marks a class as an entity mapped to a database table?'),
    ('REST APIs with Spring Boot',
     'Which annotations are typically used to build a REST controller in Spring Boot? (select all that apply)'),
    ('Backend Architecture Capstone',
     'Which HTTP status code is most appropriate after a REST endpoint successfully creates a resource?'),

    ('Relational Data Modeling',
     'What does a primary key guarantee in a relational table?'),
    ('SQL Queries & Filtering',
     'Which SQL clause filters rows before grouping?'),
    ('Joins & Aggregations',
     'Which SQL clauses are used to group rows and filter aggregated results? (select all that apply)'),
    ('Indexes & Transactions',
     'What is the main purpose of a database index?'),
    ('Data Analysis Capstone',
     'What does ACID guarantee for database transactions?'),

    ('Linux Command Line Essentials',
     'Which Linux command prints the current working directory?'),
    ('Git Branching & Collaboration',
     'Which Git command integrates changes from another branch into your current branch?'),
    ('Docker Images & Containers',
     'Which benefits are provided by running applications in Docker containers? (select all that apply)'),
    ('CI/CD Pipelines',
     'What is the primary goal of continuous integration?'),
    ('DevOps Delivery Capstone',
     'Which Docker Compose command builds images and starts the services in the background?'),

    ('Networks & HTTP Foundations',
     'Which HTTP status code means authentication is missing or invalid?'),
    ('Authentication & Password Storage',
     'Why should passwords be hashed with a slow algorithm such as BCrypt?'),
    ('Web Vulnerabilities & OWASP Top 10',
     'Which vulnerability tricks an authenticated user browser into sending unwanted requests?'),
    ('Secure Coding & Access Control',
     'Which practices reduce the risk of SQL injection? (select all that apply)'),
    ('Application Security Capstone',
     'What does the principle of least privilege recommend?')
) AS question(skill_title, content) ON question.skill_title = s.title;

INSERT INTO answer_options (question_id, content, position, is_correct)
SELECT q.id, option.content, option.position, option.is_correct
FROM questions q
JOIN quizzes qz ON qz.id = q.quiz_id
JOIN skills s ON s.id = qz.skill_id
JOIN master_trees mt ON mt.id = s.master_tree_id
JOIN learning_classes lc ON lc.id = mt.class_id
JOIN app_users u ON u.id = lc.owner_id AND u.email = 'library@masterforge.local'
JOIN (VALUES
    ('HTML & Semantic Structure', 1, '<nav>', TRUE),
    ('HTML & Semantic Structure', 2, '<main>', FALSE),
    ('HTML & Semantic Structure', 3, '<article>', FALSE),
    ('HTML & Semantic Structure', 4, '<aside>', FALSE),

    ('CSS Layout & Responsive Design', 1, 'Flexbox', FALSE),
    ('CSS Layout & Responsive Design', 2, 'CSS Grid', TRUE),
    ('CSS Layout & Responsive Design', 3, 'Float layouts', FALSE),
    ('CSS Layout & Responsive Design', 4, 'Inline-block columns', FALSE),

    ('JavaScript Fundamentals', 1, 'let', FALSE),
    ('JavaScript Fundamentals', 2, 'var', FALSE),
    ('JavaScript Fundamentals', 3, 'const', TRUE),
    ('JavaScript Fundamentals', 4, 'static', FALSE),

    ('TypeScript & Angular Components', 1, '@Output()', FALSE),
    ('TypeScript & Angular Components', 2, '@Input()', TRUE),
    ('TypeScript & Angular Components', 3, '@ViewChild()', FALSE),
    ('TypeScript & Angular Components', 4, '@Injectable()', FALSE),

    ('Frontend Mastery Capstone', 1, '@Input()', FALSE),
    ('Frontend Mastery Capstone', 2, '@NgModule()', FALSE),
    ('Frontend Mastery Capstone', 3, '@Output()', TRUE),
    ('Frontend Mastery Capstone', 4, '@Injectable()', FALSE),

    ('Java Language Foundations', 1, 'int', FALSE),
    ('Java Language Foundations', 2, 'boolean', FALSE),
    ('Java Language Foundations', 3, 'String', TRUE),
    ('Java Language Foundations', 4, 'void', FALSE),

    ('Object-Oriented Design & Collections', 1, 'List', FALSE),
    ('Object-Oriented Design & Collections', 2, 'Set', TRUE),
    ('Object-Oriented Design & Collections', 3, 'ArrayList', FALSE),
    ('Object-Oriented Design & Collections', 4, 'Queue', FALSE),

    ('SQL & JPA Persistence', 1, '@Service', FALSE),
    ('SQL & JPA Persistence', 2, '@Entity', TRUE),
    ('SQL & JPA Persistence', 3, '@RequestMapping', FALSE),
    ('SQL & JPA Persistence', 4, '@Override', FALSE),

    ('REST APIs with Spring Boot', 1, '@RestController', TRUE),
    ('REST APIs with Spring Boot', 2, '@GetMapping', TRUE),
    ('REST APIs with Spring Boot', 3, '@Entity', FALSE),
    ('REST APIs with Spring Boot', 4, '@Table', FALSE),

    ('Backend Architecture Capstone', 1, '200 OK', FALSE),
    ('Backend Architecture Capstone', 2, '201 Created', TRUE),
    ('Backend Architecture Capstone', 3, '204 No Content', FALSE),
    ('Backend Architecture Capstone', 4, '400 Bad Request', FALSE),

    ('Relational Data Modeling', 1, 'Each row is uniquely identified', TRUE),
    ('Relational Data Modeling', 2, 'Each column must be unique', FALSE),
    ('Relational Data Modeling', 3, 'Rows are returned in sorted order', FALSE),
    ('Relational Data Modeling', 4, 'Null values become impossible everywhere', FALSE),

    ('SQL Queries & Filtering', 1, 'HAVING', FALSE),
    ('SQL Queries & Filtering', 2, 'WHERE', TRUE),
    ('SQL Queries & Filtering', 3, 'ORDER BY', FALSE),
    ('SQL Queries & Filtering', 4, 'LIMIT', FALSE),

    ('Joins & Aggregations', 1, 'GROUP BY', TRUE),
    ('Joins & Aggregations', 2, 'HAVING', TRUE),
    ('Joins & Aggregations', 3, 'ORDER BY', FALSE),
    ('Joins & Aggregations', 4, 'LIMIT', FALSE),

    ('Indexes & Transactions', 1, 'Encrypt sensitive table data', FALSE),
    ('Indexes & Transactions', 2, 'Guarantee that every column is unique', FALSE),
    ('Indexes & Transactions', 3, 'Speed up lookups at the cost of extra storage and slower writes', TRUE),
    ('Indexes & Transactions', 4, 'Back up rows automatically after each change', FALSE),

    ('Data Analysis Capstone', 1, 'Atomicity, Consistency, Isolation, Durability', TRUE),
    ('Data Analysis Capstone', 2, 'Aggregation, Consistency, Indexing, Distribution', FALSE),
    ('Data Analysis Capstone', 3, 'Authorization, Caching, Isolation, Delivery', FALSE),
    ('Data Analysis Capstone', 4, 'Atomicity, Concurrency, Integrity, Distribution', FALSE),

    ('Linux Command Line Essentials', 1, 'ls', FALSE),
    ('Linux Command Line Essentials', 2, 'pwd', TRUE),
    ('Linux Command Line Essentials', 3, 'cd', FALSE),
    ('Linux Command Line Essentials', 4, 'mkdir', FALSE),

    ('Git Branching & Collaboration', 1, 'git status', FALSE),
    ('Git Branching & Collaboration', 2, 'git clone', FALSE),
    ('Git Branching & Collaboration', 3, 'git merge', TRUE),
    ('Git Branching & Collaboration', 4, 'git stash', FALSE),

    ('Docker Images & Containers', 1, 'Consistent runtime environments across machines', TRUE),
    ('Docker Images & Containers', 2, 'Isolation of application dependencies', TRUE),
    ('Docker Images & Containers', 3, 'Automatic database backups', FALSE),
    ('Docker Images & Containers', 4, 'Elimination of all application bugs', FALSE),

    ('CI/CD Pipelines', 1, 'Deploy every commit directly to production without tests', FALSE),
    ('CI/CD Pipelines', 2, 'Keep all testing on the developer laptop', FALSE),
    ('CI/CD Pipelines', 3, 'Integrate and test code changes frequently in a shared pipeline', TRUE),
    ('CI/CD Pipelines', 4, 'Replace version control with automated builds', FALSE),

    ('DevOps Delivery Capstone', 1, 'docker compose logs -f', FALSE),
    ('DevOps Delivery Capstone', 2, 'docker compose stop --all', FALSE),
    ('DevOps Delivery Capstone', 3, 'docker compose up --build -d', TRUE),
    ('DevOps Delivery Capstone', 4, 'docker compose pull --quiet', FALSE),

    ('Networks & HTTP Foundations', 1, '403 Forbidden', FALSE),
    ('Networks & HTTP Foundations', 2, '404 Not Found', FALSE),
    ('Networks & HTTP Foundations', 3, '401 Unauthorized', TRUE),
    ('Networks & HTTP Foundations', 4, '500 Internal Server Error', FALSE),

    ('Authentication & Password Storage', 1, 'It makes brute-force attempts expensive while passwords stay unrecoverable', TRUE),
    ('Authentication & Password Storage', 2, 'It allows administrators to read user passwords', FALSE),
    ('Authentication & Password Storage', 3, 'It encrypts every database column automatically', FALSE),
    ('Authentication & Password Storage', 4, 'It removes the need for HTTPS', FALSE),

    ('Web Vulnerabilities & OWASP Top 10', 1, 'SQL injection', FALSE),
    ('Web Vulnerabilities & OWASP Top 10', 2, 'Cross-Site Request Forgery (CSRF)', TRUE),
    ('Web Vulnerabilities & OWASP Top 10', 3, 'Cross-Site Scripting (XSS)', FALSE),
    ('Web Vulnerabilities & OWASP Top 10', 4, 'Denial of Service', FALSE),

    ('Secure Coding & Access Control', 1, 'Concatenate user input into SQL strings', FALSE),
    ('Secure Coding & Access Control', 2, 'Use parameterized queries', TRUE),
    ('Secure Coding & Access Control', 3, 'Validate and constrain user input', TRUE),
    ('Secure Coding & Access Control', 4, 'Store database administrator credentials in frontend code', FALSE),

    ('Application Security Capstone', 1, 'Give every user administrator rights', FALSE),
    ('Application Security Capstone', 2, 'Share one account across all services', FALSE),
    ('Application Security Capstone', 3, 'Grant users and services only the access they need', TRUE),
    ('Application Security Capstone', 4, 'Disable logging to reduce storage costs', FALSE)
) AS option(skill_title, position, content, is_correct) ON option.skill_title = s.title;
