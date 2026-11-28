package ch.dboeckli.guru.jpa.jdbc.dao;

import lombok.experimental.UtilityClass;
import lombok.extern.slf4j.Slf4j;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

import static ch.dboeckli.guru.jpa.jdbc.dao.ConnectionHandler.closeConnection;

@UtilityClass
@Slf4j
public class JdbcSupport {

    @FunctionalInterface
    public interface StatementBinder {

        void bind(PreparedStatement statement) throws SQLException;

    }

    @FunctionalInterface
    public interface RowMapper<T> {

        T map(ResultSet resultSet) throws SQLException;

    }

    public static <T> T queryForObject(DataSource dataSource, String sql, StatementBinder binder, RowMapper<T> mapper,
            String errorMessage) {
        Connection connection = null;
        PreparedStatement statement = null;
        ResultSet resultSet = null;
        try {
            connection = dataSource.getConnection();
            statement = connection.prepareStatement(sql);
            binder.bind(statement);
            resultSet = statement.executeQuery();
            if (resultSet.next()) {
                return mapper.map(resultSet);
            }
        }
        catch (SQLException e) {
            log.error("{}: {}", errorMessage, e.getMessage(), e);
            return null;
        }
        finally {
            closeConnection(resultSet, statement, connection);
        }
        return null;
    }

    public static Long insertAndReturnId(DataSource dataSource, String sql, StatementBinder binder,
            String noRowsMessage, String noIdMessage, String errorMessage) {
        Connection connection = null;
        PreparedStatement statement = null;
        ResultSet resultSet = null;
        try {
            connection = dataSource.getConnection();
            statement = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            binder.bind(statement);
            int affectedRows = statement.executeUpdate();
            if (affectedRows == 0) {
                throw new SQLException(noRowsMessage);
            }
            resultSet = statement.getGeneratedKeys();
            if (resultSet.next()) {
                return resultSet.getLong(1);
            }
            throw new SQLException(noIdMessage);
        }
        catch (SQLException e) {
            log.error("{}: {}", errorMessage, e.getMessage(), e);
            return null;
        }
        finally {
            closeConnection(resultSet, statement, connection);
        }
    }

    public static void execute(DataSource dataSource, String sql, StatementBinder binder, String errorMessage) {
        Connection connection = null;
        PreparedStatement statement = null;
        try {
            connection = dataSource.getConnection();
            statement = connection.prepareStatement(sql);
            binder.bind(statement);
            statement.execute();
        }
        catch (SQLException e) {
            log.error("{}: {}", errorMessage, e.getMessage(), e);
        }
        finally {
            closeConnection(null, statement, connection);
        }
    }

}
