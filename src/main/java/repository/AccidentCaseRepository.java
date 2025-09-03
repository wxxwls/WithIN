package repository;

import entity.AccidentCase;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface AccidentCaseRepository extends JpaRepository<AccidentCase, Long> {
    
    @Query("SELECT a FROM AccidentCase a WHERE " +
           "(:keyword IS NULL OR a.title LIKE %:keyword% OR a.description LIKE %:keyword%) AND " +
           "(:category IS NULL OR a.category = :category) AND " +
           "(:startDate IS NULL OR a.date >= :startDate) AND " +
           "(:endDate IS NULL OR a.date <= :endDate) AND " +
           "(:severity IS NULL OR a.severity = :severity) AND " +
           "(:department IS NULL OR a.department = :department)")
    List<AccidentCase> searchCases(@Param("keyword") String keyword,
                                   @Param("category") String category,
                                   @Param("startDate") LocalDate startDate,
                                   @Param("endDate") LocalDate endDate,
                                   @Param("severity") String severity,
                                   @Param("department") String department);
}