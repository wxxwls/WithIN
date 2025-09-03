package repository;

import entity.AccidentCase;
import entity.AccidentCaseFavorite;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface AccidentCaseFavoriteRepository extends JpaRepository<AccidentCaseFavorite, Long> {
    
    List<AccidentCaseFavorite> findByUserId(String userId);
    
    Optional<AccidentCaseFavorite> findByUserIdAndAccidentCase(String userId, AccidentCase accidentCase);
    
    boolean existsByUserIdAndAccidentCase(String userId, AccidentCase accidentCase);
    
    void deleteByUserIdAndAccidentCase(String userId, AccidentCase accidentCase);
}