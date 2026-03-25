SET NAMES 'utf8mb4';
-- 1. DDL (테이블 스키마 생성)
CREATE DATABASE IF NOT EXISTS teamsky CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE teamsky;

CREATE TABLE IF NOT EXISTS users (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(100) NOT NULL,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS chapters (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    title VARCHAR(100) NOT NULL,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS problems (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    chapter_id BIGINT NOT NULL,
    content TEXT NOT NULL,
    type VARCHAR(50) NOT NULL,
    subjective_answer TEXT,
    total_solve_count BIGINT NOT NULL DEFAULT 0,
    correct_solve_count BIGINT NOT NULL DEFAULT 0,
    explanation TEXT,
    FOREIGN KEY (chapter_id) REFERENCES chapters(id)
);

CREATE TABLE IF NOT EXISTS choices (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    problem_id BIGINT NOT NULL,
    content TEXT NOT NULL,
    is_correct BOOLEAN NOT NULL,
    FOREIGN KEY (problem_id) REFERENCES problems(id)
);

CREATE TABLE IF NOT EXISTS answer_histories (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    problem_id BIGINT NOT NULL,
    submitted_answer TEXT NOT NULL,
    scoring_status VARCHAR(50) NOT NULL,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(id),
    FOREIGN KEY (problem_id) REFERENCES problems(id)
);

CREATE TABLE IF NOT EXISTS user_problem_progress (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    problem_id BIGINT NOT NULL,
    status VARCHAR(50) NOT NULL,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(id),
    FOREIGN KEY (problem_id) REFERENCES problems(id)
);

CREATE INDEX idx_user_problem ON user_problem_progress (user_id, problem_id);

-- 2. DML (샘플 데이터 삽입)
INSERT INTO users (username) VALUES ('testuser1'), ('testuser2');

INSERT INTO chapters (title) VALUES ('자바 기초'), ('객체지향 설계'), ('스프링 부트');

-- Chapter 1: 자바 기초 (문제 1번, 단일 정답 객관식)
INSERT INTO problems (chapter_id, content, type, total_solve_count, correct_solve_count, explanation) 
VALUES (1, '자바의 기본 타입(Primitive type)이 아닌 것은?', 'MULTIPLE_CHOICE', 40, 25, 'String은 기본 타입이 아니라 참조 타입(Reference type)입니다.');

INSERT INTO choices (problem_id, content, is_correct) VALUES (1, 'int', false);
INSERT INTO choices (problem_id, content, is_correct) VALUES (1, 'boolean', false);
INSERT INTO choices (problem_id, content, is_correct) VALUES (1, 'String', true);
INSERT INTO choices (problem_id, content, is_correct) VALUES (1, 'char', false);

-- Chapter 1: 자바 기초 (문제 2번, 주관식)
INSERT INTO problems (chapter_id, content, type, subjective_answer, total_solve_count, correct_solve_count, explanation) 
VALUES (1, 'JVM 안에서 동작하며, 더 이상 참조되지 않는 메모리를 자동으로 해제해 주는 프로세스의 영문 약어는?', 'SUBJECTIVE', 'GC', 20, 10, '가비지 컬렉터(Garbage Collector)의 약어인 GC입니다.');

-- Chapter 2: 객체지향 설계 (문제 3번, 복수 정답 객관식)
INSERT INTO problems (chapter_id, content, type, total_solve_count, correct_solve_count, explanation) 
VALUES (2, '객체지향 프로그래밍의 4가지 주요 특징을 모두 고르시오.', 'MULTIPLE_CHOICE', 0, 0, '추상화, 캡슐화, 상속성, 다형성입니다.');

INSERT INTO choices (problem_id, content, is_correct) VALUES (3, '추상화', true);
INSERT INTO choices (problem_id, content, is_correct) VALUES (3, '캡슐화', true);
INSERT INTO choices (problem_id, content, is_correct) VALUES (3, '절차지향', false);
INSERT INTO choices (problem_id, content, is_correct) VALUES (3, '다형성', true);

-- Chapter 3: 스프링 부트 (문제 4번, 주관식, 30명이상 정답률 85.7% 노출 케이스)
INSERT INTO problems (chapter_id, content, type, subjective_answer, total_solve_count, correct_solve_count, explanation) 
VALUES (3, '스프링 부트에서 애플리케이션 시작점을 나타내는 가장 대표적인 애노테이션은?', 'SUBJECTIVE', '@SpringBootApplication', 35, 30, '@SpringBootApplication은 자동 설정과 ComponentScan을 포함합니다.');
