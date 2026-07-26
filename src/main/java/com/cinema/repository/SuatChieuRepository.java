package com.cinema.repository;

import com.cinema.model.SuatChieu;

import java.util.List;

public interface SuatChieuRepository extends Repository<SuatChieu, Integer> {
    List<SuatChieu> findByPhimId(int phimId);
}
