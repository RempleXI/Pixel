CREATE TABLE IF NOT EXISTS audit (
    audit_id INT AUTO_INCREMENT PRIMARY KEY,
    material_id INT NOT NULL,
    auditor_id INT,
    status VARCHAR(20) NOT NULL DEFAULT 'pending',
    audit_time DATETIME,
    FOREIGN KEY (material_id) REFERENCES material(material_id),
    FOREIGN KEY (auditor_id) REFERENCES account(account_id)
);

INSERT INTO account (email, username, password, permissions)
VALUES ('test@example.com', 'test', '1', 'admin');


INSERT INTO material_category (category_name, tags)
VALUES ('test','test_tag');

INSERT INTO material (title, author_id, category_id, description, file_size)
VALUES ('Test Material 1', 1, 1, 'This is a test material.', 1024),
        ('Test Material 2', 2, 1, 'This is another test material.', 2048);

INSERT INTO audit (material_id, status)
VALUES (1, 'pending'),
        (2, 'pending');