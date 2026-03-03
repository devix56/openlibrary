CREATE SCHEMA IF NOT EXISTS bookservice;

CREATE TABLE IF NOT EXISTS books
(
    id         VARCHAR(36)                 NOT NULL,
    title      VARCHAR(100)                NOT NULL,
    author     VARCHAR(100)                NOT NULL,
    status     VARCHAR(36)                 NOT NULL,
    CONSTRAINT pk_books PRIMARY KEY (id)
);