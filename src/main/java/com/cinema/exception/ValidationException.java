package com.cinema.exception;

/**
 * Ném ra khi dữ liệu người dùng nhập vào không hợp lệ
 * (tên rỗng, giá âm, ngày sai định dạng, ghế không tồn tại...).
 */
public class ValidationException extends Exception {
    public ValidationException(String message) {
        super(message);
    }
}
