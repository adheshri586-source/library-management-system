-- Library Management System - Sample Seed Data
-- Note: Spring Boot DataInitializer also seeds default demo users with live BCrypt hashes if the database is empty.
USE library_db;

INSERT INTO library_settings (id, loan_duration_days, max_loans_per_member, max_renewals, daily_fine_rate, reservation_hold_days)
VALUES (1, 14, 5, 2, 1.50, 3)
ON DUPLICATE KEY UPDATE id = id;

INSERT INTO categories (name, description) VALUES
('Computer Science', 'Software engineering, algorithms, databases, and systems'),
('Literature', 'Classic and contemporary fiction and literary works'),
('Science', 'Physics, biology, chemistry, and natural sciences'),
('History', 'World history, biographies, and historical analysis'),
('Business', 'Management, economics, finance, and entrepreneurship')
ON DUPLICATE KEY UPDATE description = VALUES(description);

INSERT INTO books (isbn, title, author, publisher, publication_year, category_id, shelf_location, description)
SELECT '978-0132350884', 'Clean Code', 'Robert C. Martin', 'Prentice Hall', 2008, c.id, 'CS-A1',
       'A handbook of agile software craftsmanship.'
FROM categories c WHERE c.name = 'Computer Science'
ON DUPLICATE KEY UPDATE title = VALUES(title);

INSERT INTO books (isbn, title, author, publisher, publication_year, category_id, shelf_location, description)
SELECT '978-0134685991', 'Effective Java', 'Joshua Bloch', 'Addison-Wesley', 2018, c.id, 'CS-A2',
       'Best practices for the Java platform (3rd Edition).'
FROM categories c WHERE c.name = 'Computer Science'
ON DUPLICATE KEY UPDATE title = VALUES(title);

INSERT INTO books (isbn, title, author, publisher, publication_year, category_id, shelf_location, description)
SELECT '978-0201633610', 'Design Patterns', 'Erich Gamma et al.', 'Addison-Wesley', 1994, c.id, 'CS-A3',
       'Elements of reusable object-oriented software.'
FROM categories c WHERE c.name = 'Computer Science'
ON DUPLICATE KEY UPDATE title = VALUES(title);

INSERT INTO books (isbn, title, author, publisher, publication_year, category_id, shelf_location, description)
SELECT '978-0743273565', 'The Great Gatsby', 'F. Scott Fitzgerald', 'Scribner', 1925, c.id, 'LIT-B1',
       'A classic American novel set in the Jazz Age.'
FROM categories c WHERE c.name = 'Literature'
ON DUPLICATE KEY UPDATE title = VALUES(title);

INSERT INTO books (isbn, title, author, publisher, publication_year, category_id, shelf_location, description)
SELECT '978-0553380163', 'A Brief History of Time', 'Stephen Hawking', 'Bantam', 1988, c.id, 'SCI-C1',
       'From the Big Bang to black holes.'
FROM categories c WHERE c.name = 'Science'
ON DUPLICATE KEY UPDATE title = VALUES(title);

INSERT INTO books (isbn, title, author, publisher, publication_year, category_id, shelf_location, description)
SELECT '978-0062316097', 'Sapiens: A Brief History of Humankind', 'Yuval Noah Harari', 'Harper', 2015, c.id, 'HIS-D1',
       'A sweeping history of the human species.'
FROM categories c WHERE c.name = 'History'
ON DUPLICATE KEY UPDATE title = VALUES(title);

INSERT INTO book_copies (book_id, barcode, status, condition_notes)
SELECT b.id, 'BC-1001-1', 'AVAILABLE', 'Good condition' FROM books b WHERE b.isbn = '978-0132350884'
ON DUPLICATE KEY UPDATE barcode = barcode;

INSERT INTO book_copies (book_id, barcode, status, condition_notes)
SELECT b.id, 'BC-1001-2', 'AVAILABLE', 'New' FROM books b WHERE b.isbn = '978-0132350884'
ON DUPLICATE KEY UPDATE barcode = barcode;

INSERT INTO book_copies (book_id, barcode, status, condition_notes)
SELECT b.id, 'BC-1002-1', 'AVAILABLE', 'Good condition' FROM books b WHERE b.isbn = '978-0134685991'
ON DUPLICATE KEY UPDATE barcode = barcode;

INSERT INTO book_copies (book_id, barcode, status, condition_notes)
SELECT b.id, 'BC-1003-1', 'AVAILABLE', 'Good condition' FROM books b WHERE b.isbn = '978-0201633610'
ON DUPLICATE KEY UPDATE barcode = barcode;

INSERT INTO book_copies (book_id, barcode, status, condition_notes)
SELECT b.id, 'BC-1004-1', 'AVAILABLE', 'Paperback' FROM books b WHERE b.isbn = '978-0743273565'
ON DUPLICATE KEY UPDATE barcode = barcode;

INSERT INTO book_copies (book_id, barcode, status, condition_notes)
SELECT b.id, 'BC-1005-1', 'AVAILABLE', 'Hardcover' FROM books b WHERE b.isbn = '978-0553380163'
ON DUPLICATE KEY UPDATE barcode = barcode;

INSERT INTO book_copies (book_id, barcode, status, condition_notes)
SELECT b.id, 'BC-1006-1', 'AVAILABLE', 'Good condition' FROM books b WHERE b.isbn = '978-0062316097'
ON DUPLICATE KEY UPDATE barcode = barcode;

-- Sample Seed Feedback
INSERT INTO feedbacks (member_id, category, title, comments, rating, status, admin_response, responded_by_id)
SELECT u.id, 'BOOK', 'Request for more Cloud Architecture titles',
       'It would be great to have more recent books on AWS and Cloud Native systems.', 5, 'REVIEWED',
       'Thank you for the suggestion! We are ordering 3 new Cloud Architecture titles this month.',
       (SELECT id FROM users WHERE email = 'admin@library.com' LIMIT 1)
FROM users u WHERE u.email = 'member@library.com'
LIMIT 1;

INSERT INTO feedbacks (member_id, category, title, comments, rating, status)
SELECT u.id, 'SERVICE', 'Quiet reading room chairs',
       'The second floor reading room chairs are very comfortable. Great work!', 5, 'PENDING'
FROM users u WHERE u.email = 'priya@library.com'
LIMIT 1;

