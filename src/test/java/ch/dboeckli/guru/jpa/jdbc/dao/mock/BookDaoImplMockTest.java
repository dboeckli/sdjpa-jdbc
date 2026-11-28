package ch.dboeckli.guru.jpa.jdbc.dao.mock;

import ch.dboeckli.guru.jpa.jdbc.dao.AuthorDao;
import ch.dboeckli.guru.jpa.jdbc.dao.BookDaoImpl;
import ch.dboeckli.guru.jpa.jdbc.domain.Book;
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
class BookDaoImplMockTest {

    @Mock
    DataSource dataSource;

    @Mock
    AuthorDao authorDao;

    @Mock
    Connection connection;

    @Mock
    PreparedStatement statement;

    @Mock
    ResultSet resultSet;

    @InjectMocks
    BookDaoImpl bookDao;

    @Test
    void getByIdReturnsNullOnSQLException() throws SQLException {
        when(dataSource.getConnection()).thenThrow(new SQLException("connection failed"));

        assertThat(bookDao.getById(1L)).isNull();
    }

    @Test
    void findBookByTitleReturnsNullOnSQLException() throws SQLException {
        when(dataSource.getConnection()).thenThrow(new SQLException("connection failed"));

        assertThat(bookDao.findBookByTitle("title")).isNull();
    }

    @Test
    void findBookByTitleReturnsNullWhenNotFound() throws SQLException {
        when(dataSource.getConnection()).thenReturn(connection);
        when(connection.prepareStatement(anyString())).thenReturn(statement);
        when(statement.executeQuery()).thenReturn(resultSet);

        assertThat(bookDao.findBookByTitle("title")).isNull();
    }

    @Test
    void saveNewBookReturnsNullWhenNoRowsAffected() throws SQLException {
        when(dataSource.getConnection()).thenReturn(connection);
        when(connection.prepareStatement(anyString(), anyInt())).thenReturn(statement);
        when(statement.executeUpdate()).thenReturn(0);

        assertThat(bookDao.saveNewBook(new Book("t", "i", "p"))).isNull();
    }

    @Test
    void saveNewBookReturnsNullWhenNoGeneratedKey() throws SQLException {
        when(dataSource.getConnection()).thenReturn(connection);
        when(connection.prepareStatement(anyString(), anyInt())).thenReturn(statement);
        when(statement.executeUpdate()).thenReturn(1);
        when(statement.getGeneratedKeys()).thenReturn(resultSet);

        assertThat(bookDao.saveNewBook(new Book("t", "i", "p"))).isNull();
    }

    @Test
    void saveNewBookReturnsNullOnSQLException() throws SQLException {
        when(dataSource.getConnection()).thenThrow(new SQLException("connection failed"));

        assertThat(bookDao.saveNewBook(new Book("t", "i", "p"))).isNull();
    }

    @Test
    void updateBookReturnsNullOnSQLException() throws SQLException {
        when(dataSource.getConnection()).thenThrow(new SQLException("connection failed"));

        Book book = new Book("t", "i", "p");
        book.setId(1L);

        assertThat(bookDao.updateBook(book)).isNull();
    }

    @Test
    void deleteBookThrowsNothingOnSQLException() throws SQLException {
        when(dataSource.getConnection()).thenThrow(new SQLException("connection failed"));

        assertThatCode(() -> bookDao.deleteBookById(1L)).doesNotThrowAnyException();
    }

}
