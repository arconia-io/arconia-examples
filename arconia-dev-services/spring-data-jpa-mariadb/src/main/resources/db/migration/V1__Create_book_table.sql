CREATE TABLE book (
    id          BIGINT AUTO_INCREMENT PRIMARY KEY NOT NULL,
    title       varchar(255) NOT NULL,
    author      varchar(255) NOT NULL,
    price       DECIMAL(10, 2) NOT NULL
) WITH SYSTEM VERSIONING;
