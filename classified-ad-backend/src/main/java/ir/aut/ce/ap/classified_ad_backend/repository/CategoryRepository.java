package ir.aut.ce.ap.classified_ad_backend.repository;

import ir.aut.ce.ap.classified_ad_backend.entity.CategoryEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface CategoryRepository extends JpaRepository<CategoryEntity, Long> {
    Optional<CategoryEntity> findByNameIgnoreCase(String name);
    boolean existsByNameIgnoreCase(String name);
    List<CategoryEntity> findByParentCategoryId(Long parentId);
}