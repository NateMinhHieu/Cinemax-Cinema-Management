package com.cinema.exception;

/**
 * Ném ra khi khách hàng cố đặt một ghế đã có người đặt trong cùng suất chiếu.
 */
public class SeatAlreadyBookedException extends Exception {
    public SeatAlreadyBookedException(String message) {
        super(message);
    }
}
