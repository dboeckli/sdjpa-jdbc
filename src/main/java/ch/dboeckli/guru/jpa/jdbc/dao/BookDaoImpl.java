package ch.dboeckli.guru.jpa.jdbc.dao;

import ch.dboeckli.guru.jpa.jdbc.domain.Book;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import javax.sql.DataSource;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;

@Component
@RequiredArgsConstructor
public class BookDaoImpl implements BookDao {

    private final DataSource dataSource;

    private final AuthorDao authorDao;

    @Override
    public Book getById(Long id) {
        return JdbcSupport.queryForObject(dataSource,
                "SELECT id, isbn, publisher, title, author_id FROM book where id = ?",
                statement -> statement.setLong(1, id), this::getBookFromRS, "Error while retrieving book by ID");
    }

    @Override
    public Book findBookByTitle(String title) {
        return JdbcSupport.queryForObject(dataSource,
                "SELECT id, isbn, publisher, title, author_id FROM book where title = ?",
                statement -> statement.setString(1, title), this::getBookFromRS,
                "Error while retrieving book by Title");
    }

    @Override
    public Book saveNewBook(Book book) {
        Long id = JdbcSupport.insertAndReturnId(dataSource,
                "INSERT INTO book (isbn, publisher, title, author_id) VALUES (?, ?, ?, ?)", statement -> {
                    statement.setString(1, book.getIsbn());
                    statement.setString(2, book.getPublisher());
                    statement.setString(3, book.getTitle());
                    if (book.getAuthorId() != null) {
                        statement.setLong(4, book.getAuthorId().getId());
                    }
                    else {
                        statement.setNull(4, Types.BIGINT);
                    }
                }, "Creating book failed, no rows affected.", "Creating book failed, no ID obtained.",
                "Error while creating book");
        return id == null ? null : this.getById(id);
    }

    @Override
    public Book updateBook(Book book) {
        JdbcSupport.execute(dataSource,
                "UPDATE book set isbn = ?, publisher = ?, title = ?, author_id = ? where id = ?", statement -> {
                    statement.setString(1, book.getIsbn());
                    statement.setString(2, book.getPublisher());
                    statement.setString(3, book.getTitle());
                    if (book.getAuthorId() != null) {
                        statement.setLong(4, book.getAuthorId().getId());
                    }
                    else {
                        statement.setNull(4, Types.BIGINT);
                    }
                    statement.setLong(5, book.getId());
                }, "Error while updating book");
        return this.getById(book.getId());
    }

    @Override
    public void deleteBookById(Long id) {
        JdbcSupport.execute(dataSource, "DELETE from book where id = ?", statement -> statement.setLong(1, id),
                "Error while deleting book");
    }

    private Book getBookFromRS(ResultSet resultSet) throws SQLException {
        Book book = new Book();
        book.setId(resultSet.getLong("id"));
        book.setIsbn(resultSet.getString("isbn"));
        book.setPublisher(resultSet.getString("publisher"));
        book.setTitle(resultSet.getString("title"));
        book.setAuthorId(authorDao.getById(resultSet.getLong("author_id")));
        return book;
    }

}
