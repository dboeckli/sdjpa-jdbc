package ch.dboeckli.guru.jpa.jdbc.dao;

import ch.dboeckli.guru.jpa.jdbc.domain.Author;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import javax.sql.DataSource;
import java.sql.ResultSet;
import java.sql.SQLException;

@Component
@RequiredArgsConstructor
public class AuthorDaoImpl implements AuthorDao {

    private final DataSource dataSource;

    @Override
    public Author getById(Long id) {
        return JdbcSupport.queryForObject(dataSource, "SELECT id, first_name, last_name FROM author where id = ?",
                statement -> statement.setLong(1, id), this::getAuthorFromResultSet,
                "Error while retrieving author by ID");
    }

    @Override
    public Author findAuthorByName(String firstName, String lastName) {
        return JdbcSupport.queryForObject(dataSource,
                "SELECT id, first_name, last_name FROM author where first_name = ? and last_name = ?", statement -> {
                    statement.setString(1, firstName);
                    statement.setString(2, lastName);
                }, this::getAuthorFromResultSet, "Error while retrieving author by Name");
    }

    @Override
    public Author createAuthor(Author author) {
        Long id = JdbcSupport.insertAndReturnId(dataSource, "INSERT INTO author (first_name, last_name) VALUES (?, ?)",
                statement -> {
                    statement.setString(1, author.getFirstName());
                    statement.setString(2, author.getLastName());
                }, "Creating author failed, no rows affected.", "Creating author failed, no ID obtained.",
                "Error while creating author");
        return id == null ? null : this.getById(id);
    }

    @Override
    public Author updateAuthor(Author author) {
        JdbcSupport.execute(dataSource, "UPDATE author set first_name = ?, last_name = ? where author.id = ?",
                statement -> {
                    statement.setString(1, author.getFirstName());
                    statement.setString(2, author.getLastName());
                    statement.setLong(3, author.getId());
                }, "Error while updating author");
        return this.getById(author.getId());
    }

    @Override
    public void deleteAuthorById(Long id) {
        JdbcSupport.execute(dataSource, "DELETE from author where id = ?", statement -> statement.setLong(1, id),
                "Error while deleting author");
    }

    private Author getAuthorFromResultSet(ResultSet resultSet) throws SQLException {
        Author author = new Author();
        author.setId(resultSet.getLong("id"));
        author.setFirstName(resultSet.getString("first_name"));
        author.setLastName(resultSet.getString("last_name"));
        return author;
    }

}
