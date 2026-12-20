CREATE TABLE book (
    id      BIGSERIAL PRIMARY KEY NOT NULL,
    title   varchar(255) NOT NULL,
    author  varchar(255) NOT NULL,
    genres  varchar(255)[] NOT NULL
);
