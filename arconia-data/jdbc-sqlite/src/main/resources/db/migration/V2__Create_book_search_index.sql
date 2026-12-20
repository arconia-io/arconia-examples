-- Full-text index over the book table, which stays the only place where the text is stored.
CREATE VIRTUAL TABLE book_search USING fts5(title, author, content='book', content_rowid='id');

CREATE TRIGGER book_after_insert AFTER INSERT ON book BEGIN
    INSERT INTO book_search (rowid, title, author) VALUES (new.id, new.title, new.author);
END;

CREATE TRIGGER book_after_update AFTER UPDATE ON book BEGIN
    INSERT INTO book_search (book_search, rowid, title, author) VALUES ('delete', old.id, old.title, old.author);
    INSERT INTO book_search (rowid, title, author) VALUES (new.id, new.title, new.author);
END;

CREATE TRIGGER book_after_delete AFTER DELETE ON book BEGIN
    INSERT INTO book_search (book_search, rowid, title, author) VALUES ('delete', old.id, old.title, old.author);
END;
