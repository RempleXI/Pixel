USE pixel_demo_db;

CREATE TABLE IF NOT EXISTS account (
                                        account_id INT AUTO_INCREMENT PRIMARY KEY,
                                        email VARCHAR(255) UNIQUE NOT NULL,
                                        username VARCHAR(50) NOT NULL,
                                        password VARCHAR(255) NOT NULL,
                                        permissions ENUM('admin', 'user', 'auditor') DEFAULT 'user'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;


CREATE TABLE IF NOT EXISTS material_category (
                                        category_id INT AUTO_INCREMENT PRIMARY KEY,
                                        category_name VARCHAR(50) NOT NULL UNIQUE,
                                        tags VARCHAR(255)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS material (
                                        material_id INT AUTO_INCREMENT PRIMARY KEY,
                                        title VARCHAR(255) NOT NULL,
                                        author_id INT NOT NULL,
                                        category_id INT NOT NULL,
                                        description TEXT,
                                        upload_time DATETIME DEFAULT CURRENT_TIMESTAMP,
                                        file_size BIGINT NOT NULL,
                                        FOREIGN KEY (author_id) REFERENCES account(account_id),
                                        FOREIGN KEY (category_id) REFERENCES material_category(category_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;



CREATE TABLE IF NOT EXISTS purchase (
                                        purchase_id INT AUTO_INCREMENT PRIMARY KEY,
                                        account_id INT NOT NULL,
                                        material_id INT NOT NULL,
                                        purchase_time DATETIME DEFAULT CURRENT_TIMESTAMP,
                                        FOREIGN KEY (account_id) REFERENCES account(account_id),
                                        FOREIGN KEY (material_id) REFERENCES material(material_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS audit (
                                        audit_id INT AUTO_INCREMENT PRIMARY KEY,
                                        material_id INT NOT NULL,
                                        auditor_id INT NOT NULL,
                                        status ENUM('pending', 'published', 'archived') DEFAULT 'pending',
                                        audit_time DATETIME DEFAULT CURRENT_TIMESTAMP,
                                        FOREIGN KEY (material_id) REFERENCES material(material_id),
                                        FOREIGN KEY (auditor_id) REFERENCES account(account_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS comment (
                                        comment_id INT AUTO_INCREMENT PRIMARY KEY,
                                        material_id INT NOT NULL,
                                        account_id INT NOT NULL,
                                        content TEXT NOT NULL,
                                        comment_time DATETIME DEFAULT CURRENT_TIMESTAMP,
                                        FOREIGN KEY (material_id) REFERENCES material(material_id),
                                        FOREIGN KEY (account_id) REFERENCES account(account_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS storage (
                                        storage_id INT AUTO_INCREMENT PRIMARY KEY,
                                        material_id INT NOT NULL,
                                        category_id INT NOT NULL,
                                        storage_path VARCHAR(255) NOT NULL,
                                        FOREIGN KEY (material_id) REFERENCES material(material_id),
                                        FOREIGN KEY (category_id) REFERENCES material_category(category_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
