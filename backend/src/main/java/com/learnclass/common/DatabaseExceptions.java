package com.learnclass.common;

import jakarta.persistence.OptimisticLockException;
import org.hibernate.exception.JDBCConnectionException;
import org.springframework.dao.DataAccessResourceFailureException;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.dao.TransientDataAccessException;
import org.springframework.transaction.CannotCreateTransactionException;

import java.net.ConnectException;
import java.net.SocketException;
import java.net.SocketTimeoutException;
import java.net.UnknownHostException;
import java.sql.SQLException;
import java.sql.SQLRecoverableException;
import java.sql.SQLTransientException;
import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.Set;

/**
 * QA-06 / SUP-23: Classifies whether a data-access or transaction failure reflects
 * genuine database infrastructure/transient unavailability (503 SERVICE_UNAVAILABLE)
 * rather than a non-transient SQL/programming bug (500 INTERNAL_ERROR).
 */
public final class DatabaseExceptions {

    private DatabaseExceptions() {}

    /** KT-001: dòng đã bị transaction khác sửa hoặc xóa. Spring xếp lỗi này vào nhóm Transient nhưng DB vẫn phục vụ. */
    public static boolean isWriteConflict(Throwable ex) {
        Set<Throwable> visited = Collections.newSetFromMap(new IdentityHashMap<>());
        for (Throwable current = ex; current != null && visited.add(current); current = current.getCause()) {
            if (current instanceof OptimisticLockingFailureException || current instanceof OptimisticLockException) {
                return true;
            }
        }
        return false;
    }

    public static boolean isDatabaseUnavailable(Throwable ex) {
        if (isWriteConflict(ex)) return false;
        Set<Throwable> visited = Collections.newSetFromMap(new IdentityHashMap<>());
        Throwable current = ex;
        while (current != null && visited.add(current)) {
            if (current instanceof DataAccessResourceFailureException
                    || current instanceof TransientDataAccessException
                    || current instanceof CannotCreateTransactionException
                    || current instanceof JDBCConnectionException
                    || current instanceof SQLTransientException
                    || current instanceof SQLRecoverableException
                    || current instanceof ConnectException
                    || current instanceof SocketException
                    || current instanceof SocketTimeoutException
                    || current instanceof UnknownHostException) {
                return true;
            }
            if (current instanceof SQLException sqlEx && isConnectionOrShutdownSqlState(sqlEx.getSQLState())) {
                return true;
            }
            current = current.getCause();
        }
        return false;
    }

    private static boolean isConnectionOrShutdownSqlState(String sqlState) {
        if (sqlState == null || sqlState.isBlank()) {
            return false;
        }
        // SQL standard class 08 (connection exceptions) & PostgreSQL 57P01/57P02/57P03 (shutdown / cannot connect)
        return sqlState.startsWith("08")
                || "57P01".equals(sqlState)
                || "57P02".equals(sqlState)
                || "57P03".equals(sqlState);
    }
}
