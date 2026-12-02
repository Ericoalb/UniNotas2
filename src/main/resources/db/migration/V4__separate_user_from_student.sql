CREATE SEQUENCE IF NOT EXISTS users_seq START WITH 1 INCREMENT BY 50;

CREATE TABLE IF NOT EXISTS users (
    id INT PRIMARY KEY,
    email VARCHAR(255) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL
);

CREATE TABLE IF NOT EXISTS user_roles (
    user_id INT NOT NULL,
    role_id INT NOT NULL,
    PRIMARY KEY (user_id, role_id),
    CONSTRAINT fk_user_roles_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    CONSTRAINT fk_user_roles_role FOREIGN KEY (role_id) REFERENCES roles(id)
);

ALTER TABLE student ADD COLUMN IF NOT EXISTS user_id INT UNIQUE;

INSERT INTO users (id, email, password)
SELECT id, email, password FROM student
ON CONFLICT (email) DO NOTHING;

SELECT setval('users_seq', COALESCE((SELECT MAX(id) FROM users), 1));

UPDATE student s
SET user_id = u.id
FROM users u
WHERE s.email = u.email AND s.user_id IS NULL;

INSERT INTO user_roles (user_id, role_id)
SELECT s.user_id, sr.role_id
FROM student_roles sr
JOIN student s ON s.id = sr.student_id
WHERE s.user_id IS NOT NULL
ON CONFLICT DO NOTHING;

ALTER TABLE refresh_token ADD COLUMN IF NOT EXISTS user_id INT;

UPDATE refresh_token rt
SET user_id = s.user_id
FROM student s
WHERE rt.student_id = s.id AND rt.user_id IS NULL;

DELETE FROM refresh_token WHERE user_id IS NULL;

ALTER TABLE refresh_token ALTER COLUMN user_id SET NOT NULL;
ALTER TABLE refresh_token DROP COLUMN IF EXISTS student_id CASCADE;
ALTER TABLE refresh_token ADD CONSTRAINT fk_refresh_token_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE;

ALTER TABLE student ALTER COLUMN user_id SET NOT NULL;
ALTER TABLE student ADD CONSTRAINT fk_student_user FOREIGN KEY (user_id) REFERENCES users(id);

ALTER TABLE student DROP COLUMN IF EXISTS email CASCADE;
ALTER TABLE student DROP COLUMN IF EXISTS password CASCADE;
ALTER TABLE student DROP COLUMN IF EXISTS college CASCADE;
ALTER TABLE student DROP COLUMN IF EXISTS course CASCADE;

DROP TABLE IF EXISTS student_roles;
