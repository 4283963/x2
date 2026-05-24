package com.lab.formulaserver.repository;

import com.lab.formulaserver.entity.Formula;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface FormulaRepository extends JpaRepository<Formula, Long> {

    Optional<Formula> findByCode(String code);

    List<Formula> findByCategory(String category);

    @Query("SELECT f FROM Formula f WHERE f.name LIKE %:keyword% OR f.code LIKE %:keyword%")
    List<Formula> searchByKeyword(String keyword);

    @Query("SELECT DISTINCT f.category FROM Formula f WHERE f.category IS NOT NULL")
    List<String> findAllCategories();

    boolean existsByCode(String code);
}
