package service;

import entity.AccidentCase;
import entity.AccidentCaseFavorite;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import repository.AccidentCaseRepository;
import repository.AccidentCaseFavoriteRepository;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional
public class AccidentCaseService {
    
    @Autowired
    private AccidentCaseRepository accidentCaseRepository;
    
    @Autowired
    private AccidentCaseFavoriteRepository favoriteRepository;
    
    // 사고 사례 검색
    public List<AccidentCase> searchCases(String keyword, String category, 
                                          LocalDate startDate, LocalDate endDate, 
                                          String severity, String department) {
        return accidentCaseRepository.searchCases(keyword, category, startDate, 
                                                  endDate, severity, department);
    }
    
    // 즐겨찾기 조회
    public List<AccidentCase> getFavorites(String userId) {
        List<AccidentCaseFavorite> favorites = favoriteRepository.findByUserId(userId);
        return favorites.stream()
                .map(AccidentCaseFavorite::getAccidentCase)
                .collect(Collectors.toList());
    }
    
    // 즐겨찾기 추가
    public AccidentCaseFavorite addFavorite(String userId, Long caseId) {
        AccidentCase accidentCase = accidentCaseRepository.findById(caseId)
                .orElseThrow(() -> new RuntimeException("해당 사례를 찾을 수 없습니다."));
        
        if (favoriteRepository.existsByUserIdAndAccidentCase(userId, accidentCase)) {
            throw new RuntimeException("이미 즐겨찾기에 추가된 사례입니다.");
        }
        
        AccidentCaseFavorite favorite = new AccidentCaseFavorite(userId, accidentCase);
        return favoriteRepository.save(favorite);
    }
    
    // 즐겨찾기 삭제
    public void removeFavorite(String userId, Long caseId) {
        AccidentCase accidentCase = accidentCaseRepository.findById(caseId)
                .orElseThrow(() -> new RuntimeException("해당 사례를 찾을 수 없습니다."));
        
        AccidentCaseFavorite favorite = favoriteRepository
                .findByUserIdAndAccidentCase(userId, accidentCase)
                .orElseThrow(() -> new RuntimeException("즐겨찾기에서 해당 사례를 찾을 수 없습니다."));
        
        favoriteRepository.delete(favorite);
    }
}