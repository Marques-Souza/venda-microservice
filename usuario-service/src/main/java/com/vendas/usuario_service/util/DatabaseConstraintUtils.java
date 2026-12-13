package com.vendas.usuario_service.util;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.core.NestedExceptionUtils;

import java.sql.SQLException;

public final class DatabaseConstraintUtils {

    private static final String UNIQUE_VIOLATION_SQL_STATE = "23505";

    private DatabaseConstraintUtils() {
    }

    public static boolean isUniqueViolation(DataIntegrityViolationException exception) {
        Throwable cause = NestedExceptionUtils.getMostSpecificCause(exception);
        return cause instanceof SQLException sqlException
                && UNIQUE_VIOLATION_SQL_STATE.equals(sqlException.getSQLState());
    }
}
