CREATE SCHEMA IF NOT EXISTS userservice;

CREATE TABLE IF NOT EXISTS users
(
    id         VARCHAR(36)                 NOT NULL,
    name       VARCHAR(50)                 NOT NULL,
    email      VARCHAR(100)                NOT NULL,
    password   VARCHAR(36)                 NOT NULL,
    CONSTRAINT pk_users PRIMARY KEY (id)
);