ALTER TABLE audit MODIFY COLUMN status ENUM('pending', 'published', 'archived') DEFAULT 'pending';
