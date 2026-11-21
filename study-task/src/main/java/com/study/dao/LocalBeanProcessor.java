package com.study.dao;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.LocalDate;
import java.time.LocalDateTime;
import org.apache.commons.dbutils.GenerousBeanProcessor;

/**
 * 让 DBUtils 的 BeanHandler 支持 snake_case 列名与 java.time 类型。
 */
public class LocalBeanProcessor extends GenerousBeanProcessor {

    @Override
    protected Object processColumn(ResultSet rs, int index, Class<?> propType) throws SQLException {
        if (propType.equals(LocalDate.class)) {
            java.sql.Date date = rs.getDate(index);
            return date == null ? null : date.toLocalDate();
        }
        if (propType.equals(LocalDateTime.class)) {
            Timestamp timestamp = rs.getTimestamp(index);
            return timestamp == null ? null : timestamp.toLocalDateTime();
        }
        return super.processColumn(rs, index, propType);
    }
}
