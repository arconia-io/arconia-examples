CREATE TABLE book (
    id          BIGINT AUTO_INCREMENT PRIMARY KEY NOT NULL,
    title       varchar(255) NOT NULL,
    author      varchar(255) NOT NULL,
    description text NOT NULL,
    FULLTEXT INDEX book_fulltext_idx (title, description)
);
