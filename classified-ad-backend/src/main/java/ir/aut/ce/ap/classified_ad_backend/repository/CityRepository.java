package ir.aut.ce.ap.classified_ad_backend.repository;

import ir.aut.ce.ap.classified_ad_backend.entity.CityEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface CityRepository extends JpaRepository<CityEntity, Long> {
    Optional<CityEntity> findByNameIgnoreCase(String name);
    boolean existsByNameIgnoreCase(String name);
}