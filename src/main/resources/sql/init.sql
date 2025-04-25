INSERT INTO account (email, username, password, permissions)
VALUES ('test@example.com', 'test', '1', 'admin');


INSERT INTO material_category (category_name, tags)
VALUES ('test','test_tag');

INSERT INTO material (title, author_id, category_id, description, file_size)
VALUES ('Test Material 1', 1, 1, 'This is a test material.', 1024),
        ('Test Material 2', 2, 1, 'This is another test material.', 2048);