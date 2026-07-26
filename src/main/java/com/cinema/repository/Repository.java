package com.cinema.repository;

import com.cinema.exception.NotFoundException;

import java.util.List;

/**
 * GENERIC + REPOSITORY PATTERN: interface chung cho mọi thao tác CRUD,
 * tham số hóa theo kiểu thực thể T và kiểu khóa chính ID.
 * Mỗi entity (Phim, PhongChieu, SuatChieu, KhachHang, Ve) sẽ có một
 * interface con kế thừa Repository<T, ID> và một lớp Impl dùng JDBC.
 *
 * @param <T>  kiểu thực thể (Phim, KhachHang, ...)
 * @param <ID> kiểu khóa chính (Integer)
 */
public interface Repository<T, ID> {
    T save(T entity);

    void update(T entity) throws NotFoundException;

    void deleteById(ID id) throws NotFoundException;

    T findById(ID id) throws NotFoundException;

    List<T> findAll();
}
