package com.cinema.repository;

import com.cinema.model.Phim;

import java.util.List;

public interface PhimRepository extends Repository<Phim, Integer> {
    List<Phim> timTheoTen(String tuKhoa);
}
