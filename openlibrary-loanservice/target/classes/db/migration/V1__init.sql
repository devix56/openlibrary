CREATE SCHEMA IF NOT EXISTS loanservice;

CREATE TABLE IF NOT EXISTS loans
(
    id         VARCHAR(36)                 NOT NULL,
    user_id    VARCHAR(50)                 NOT NULL,
    book_id    VARCHAR(100)                NOT NULL,
    loan_date   TIMESTAMP                   NOT NULL,
    status     VARCHAR(36)                 NOT NULL,
    CONSTRAINT pk_loans PRIMARY KEY (id)
);