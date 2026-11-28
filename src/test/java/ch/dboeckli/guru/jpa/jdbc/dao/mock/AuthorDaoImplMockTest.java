package ch.dboeckli.guru.jpa.jdbc.dao.mock;

import ch.dboeckli.guru.jpa.jdbc.dao.AuthorDaoImpl;
import ch.dboeckli.guru.jpa.jdbc.domain.Author;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AuthorDaoImplMockTest {

    @Mock
    DataSource dataSource;

    @Mock
    Connection connection;

    @Mock
    PreparedStatement statement;

    @Mock
    ResultSet resultSet;

    @InjectMocks
    AuthorDaoImpl authorDao;

    @Test
    void getByIdReturnsNullOnSQLException() throws SQLException {
        when(dataSource.getConnection()).thenThrow(new SQLException("connection failed"));

        assertThat(authorDao.getById(1L)).isNull();
    }

    @Test
    void findAuthorByNameReturnsNullOnSQLException() throws SQLException {
        when(dataSource.getConnection()).thenThrow(new SQLException("connection failed"));

        assertThat(authorDao.findAuthorByName("John", "Doe")).isNull();
    }

    @Test
    void createAuthorReturnsNullWhenNoRowsAffected() throws SQLException {
        when(dataSource.getConnection()).thenReturn(connection);
        when(connection.prepareStatement(anyString(), anyInt())).thenReturn(statement);
        when(statement.executeUpdate()).thenReturn(0);

        assertThat(authorDao.createAuthor(new Author())).isNull();
    }

    @Test
    void createAuthorReturnsNullWhenNoGeneratedKey() throws SQLException {
        when(dataSource.getConnection()).thenReturn(connection);
        when(connection.prepareStatement(anyString(), anyInt())).thenReturn(statement);
        when(statement.executeUpdate()).thenReturn(1);
        when(statement.getGeneratedKeys()).thenReturn(resultSet);

        assertThat(authorDao.createAuthor(new Author())).isNull();
    }

    @Test
    void createAuthorReturnsNullOnSQLException() throws SQLException {
        when(dataSource.getConnection()).thenThrow(new SQLException("connection failed"));

        assertThat(authorDao.createAuthor(new Author())).isNull();
    }

    @Test
    void updateAuthorReturnsNullOnSQLException() throws SQLException {
        when(dataSource.getConnection()).thenThrow(new SQLException("connection failed"));

        Author author = new Author();
        author.setId(1L);

        assertThat(authorDao.updateAuthor(author)).isNull();
    }

    @Test
    void deleteAuthorThrowsNothingOnSQLException() throws SQLException {
        when(dataSource.getConnection()).thenThrow(new SQLException("connection failed"));

        assertThatCode(() -> authorDao.deleteAuthorById(1L)).doesNotThrowAnyException();
    }

}
