package com.cinema.exception;

/**
 * Bọc (wrap) các lỗi truy cập cơ sở dữ liệu (SQLException) thành exception
 * riêng của ứng dụng, giúp lớp service/controller không phụ thuộc trực tiếp vào java.sql.
 */
public class DataAccessException extends RuntimeException {
    public DataAccessException(String message, Throwable cause) {
        super(message, cause);
    }
}
