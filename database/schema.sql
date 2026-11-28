-- Library Management System - MySQL 8+ Schema
CREATE DATABASE IF NOT EXISTS library_db
  CHARACTER SET utf8mb4
  COLLATE utf8mb4_unicode_ci;

USE library_db;

CREATE TABLE IF NOT EXISTS users (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    full_name VARCHAR(120) NOT NULL,
    father_name VARCHAR(120),
    enrollment_number VARCHAR(60),
    gender VARCHAR(20),
    department VARCHAR(100),
    course VARCHAR(100),
    year VARCHAR(30),
    semester VARCHAR(30),
    state VARCHAR(100),
    district VARCHAR(100),
    aadhaar_id VARCHAR(30),
    email VARCHAR(150) NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL,
    role ENUM('ADMIN', 'LIBRARIAN', 'STUDENT', 'FACULTY', 'MEMBER') NOT NULL DEFAULT 'STUDENT',
    phone VARCHAR(30),
    address VARCHAR(255),
    membership_code VARCHAR(40) UNIQUE,
    active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS categories (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL UNIQUE,
    description VARCHAR(255)
);

CREATE TABLE IF NOT EXISTS books (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    isbn VARCHAR(20) NOT NULL UNIQUE,
    title VARCHAR(200) NOT NULL,
    author VARCHAR(150) NOT NULL,
    publisher VARCHAR(150),
    publication_year INT,
    category_id BIGINT NOT NULL,
    shelf_location VARCHAR(60),
    description TEXT,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_books_category FOREIGN KEY (category_id) REFERENCES categories(id)
);

CREATE TABLE IF NOT EXISTS book_copies (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    book_id BIGINT NOT NULL,
    barcode VARCHAR(60) NOT NULL UNIQUE,
    status ENUM('AVAILABLE', 'ISSUED', 'RESERVED', 'MAINTENANCE', 'LOST') NOT NULL DEFAULT 'AVAILABLE',
    condition_notes VARCHAR(255),
    CONSTRAINT fk_copies_book FOREIGN KEY (book_id) REFERENCES books(id) ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS loans (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    book_copy_id BIGINT NOT NULL,
    member_id BIGINT NOT NULL,
    issued_by_id BIGINT,
    issue_date DATE NOT NULL,
    due_date DATE NOT NULL,
    return_date DATE,
    renewal_count INT NOT NULL DEFAULT 0,
    status ENUM('ACTIVE', 'RETURNED', 'OVERDUE') NOT NULL DEFAULT 'ACTIVE',
    notes VARCHAR(255),
    CONSTRAINT fk_loans_copy FOREIGN KEY (book_copy_id) REFERENCES book_copies(id),
    CONSTRAINT fk_loans_member FOREIGN KEY (member_id) REFERENCES users(id),
    CONSTRAINT fk_loans_issuer FOREIGN KEY (issued_by_id) REFERENCES users(id)
);

CREATE TABLE IF NOT EXISTS reservations (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    book_id BIGINT NOT NULL,
    member_id BIGINT NOT NULL,
    request_date TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    queue_position INT NOT NULL,
    status ENUM('PENDING', 'READY', 'FULFILLED', 'CANCELLED', 'EXPIRED') NOT NULL DEFAULT 'PENDING',
    expires_at DATE,
    CONSTRAINT fk_reservations_book FOREIGN KEY (book_id) REFERENCES books(id),
    CONSTRAINT fk_reservations_member FOREIGN KEY (member_id) REFERENCES users(id)
);

CREATE TABLE IF NOT EXISTS fines (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    loan_id BIGINT,
    member_id BIGINT NOT NULL,
    amount DECIMAL(10, 2) NOT NULL,
    reason VARCHAR(255) NOT NULL,
    status ENUM('UNPAID', 'PAID', 'WAIVED') NOT NULL DEFAULT 'UNPAID',
    issued_date DATE NOT NULL,
    paid_date DATE,
    CONSTRAINT fk_fines_loan FOREIGN KEY (loan_id) REFERENCES loans(id),
    CONSTRAINT fk_fines_member FOREIGN KEY (member_id) REFERENCES users(id)
);

CREATE TABLE IF NOT EXISTS library_settings (
    id BIGINT PRIMARY KEY,
    loan_duration_days INT NOT NULL DEFAULT 14,
    max_loans_per_member INT NOT NULL DEFAULT 5,
    max_renewals INT NOT NULL DEFAULT 2,
    daily_fine_rate DECIMAL(10, 2) NOT NULL DEFAULT 1.50,
    reservation_hold_days INT NOT NULL DEFAULT 3
);

CREATE TABLE IF NOT EXISTS feedbacks (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    member_id BIGINT NOT NULL,
    category VARCHAR(50) NOT NULL DEFAULT 'GENERAL',
    title VARCHAR(150) NOT NULL,
    comments TEXT NOT NULL,
    rating INT NOT NULL DEFAULT 5,
    status ENUM('PENDING', 'REVIEWED', 'RESOLVED') NOT NULL DEFAULT 'PENDING',
    admin_response TEXT,
    responded_by_id BIGINT,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT fk_feedbacks_member FOREIGN KEY (member_id) REFERENCES users(id),
    CONSTRAINT fk_feedbacks_responder FOREIGN KEY (responded_by_id) REFERENCES users(id)
);

CREATE INDEX idx_books_title ON books(title);
CREATE INDEX idx_books_author ON books(author);
CREATE INDEX idx_loans_member_status ON loans(member_id, status);
CREATE INDEX idx_loans_due_date ON loans(due_date);
CREATE INDEX idx_reservations_book_status ON reservations(book_id, status);
CREATE INDEX idx_fines_member_status ON fines(member_id, status);
CREATE INDEX idx_feedbacks_member_status ON feedbacks(member_id, status);
