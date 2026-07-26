package com.cinema.exception;

/**
 * Ném ra khi không tìm thấy đối tượng (Phim, Suất chiếu, Khách hàng, Vé...) trong hệ thống.
 */
public class NotFoundException extends Exception {
    public NotFoundException(String message) {
        super(message);
    }
}
