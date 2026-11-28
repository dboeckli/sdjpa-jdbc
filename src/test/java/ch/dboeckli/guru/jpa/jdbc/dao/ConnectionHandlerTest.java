package ch.dboeckli.guru.jpa.jdbc.dao;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import static org.assertj.core.api.Assertions.assertThatCode;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
class ConnectionHandlerTest {

    @Mock
    ResultSet resultSet;

    @Mock
    PreparedStatement statement;

    @Mock
    Connection connection;

    @Test
    void closesAllResources() throws SQLException {
        ConnectionHandler.closeConnection(resultSet, statement, connection);

        verify(resultSet).close();
        verify(statement).close();
        verify(connection).close();
    }

    @Test
    void doesNotThrowWhenResultSetCloseFails() throws SQLException {
        doThrow(new SQLException("close failed")).when(resultSet).close();

        assertThatCode(() -> ConnectionHandler.closeConnection(resultSet, statement, connection))
            .doesNotThrowAnyException();
    }

    @Test
    void handlesNullArguments() {
        assertThatCode(() -> ConnectionHandler.closeConnection(null, null, null)).doesNotThrowAnyException();
    }

}
