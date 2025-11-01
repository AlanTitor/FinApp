package com.mariana.repository;

import com.mariana.model.Category;
import com.mariana.model.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CategoryRepository extends JpaRepository<Category, Long> {
    List<Category> findByUser(User user);
    List<Category> findByType(String type);
}
