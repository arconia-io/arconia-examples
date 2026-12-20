CREATE TABLE book (
    id      BIGSERIAL PRIMARY KEY NOT NULL,
    title   varchar(255) NOT NULL,
    author  varchar(255) NOT NULL,
    details jsonb NOT NULL
);

CREATE INDEX book_details_idx ON book USING gin (details jsonb_path_ops);
