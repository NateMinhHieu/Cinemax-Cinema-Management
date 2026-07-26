package com.cinema.model;

public enum LoaiVe {
    THUONG("Vé Thường"),
    VIP("Vé VIP"),
    DOI("Vé Đôi (Sweetbox)");

    private final String nhan;

    LoaiVe(String nhan) {
        this.nhan = nhan;
    }

    public String getNhan() {
        return nhan;
    }

    @Override
    public String toString() {
        return nhan;
    }
}
