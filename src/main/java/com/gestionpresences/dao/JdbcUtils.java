package com.gestionpresences.dao;

import java.sql.ResultSet;
import java.sql.SQLException;

final class JdbcUtils {

    private JdbcUtils() {}

    /** Lit une colonne entiere pouvant etre NULL (rs.getLong renverrait 0). */
    static Long getNullableLong(ResultSet rs, String column) throws SQLException {
        long value = rs.getLong(column);
        return rs.wasNull() ? null : value;
    }
}
