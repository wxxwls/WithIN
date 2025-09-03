package controller;

import entity.AccidentCase;
import entity.AccidentCaseFavorite;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import service.AccidentCaseService;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/accident-cases")
@CrossOrigin(origins = "*")
public class AccidentCaseController {
    
    @Autowired
    private AccidentCaseService accidentCaseService;
    
    // 1. 업무상 제재/사고 사례 검색
    @GetMapping("/search")
    public ResponseEntity<Map<String, Object>> searchCases(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String category,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate,
            @RequestParam(required = false) String severity,
            @RequestParam(required = false) String department) {
        
        try {
            List<AccidentCase> results = accidentCaseService.searchCases(
                    keyword, category, startDate, endDate, severity, department);
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("data", results);
            response.put("total", results.size());
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("success", false);
            errorResponse.put("message", "검색 중 오류가 발생했습니다.");
            errorResponse.put("error", e.getMessage());
            
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorResponse);
        }
    }
    
    // 2. 업무상 제재/사고 사례 즐겨찾기 조회
    @GetMapping("/favorites")
    public ResponseEntity<Map<String, Object>> getFavorites(
            @RequestHeader(value = "user-id", defaultValue = "defaultUser") String userId) {
        
        try {
            List<AccidentCase> favorites = accidentCaseService.getFavorites(userId);
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("data", favorites);
            response.put("total", favorites.size());
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("success", false);
            errorResponse.put("message", "즐겨찾기 조회 중 오류가 발생했습니다.");
            errorResponse.put("error", e.getMessage());
            
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorResponse);
        }
    }
    
    // 3. 업무상 제재/사고 사례 즐겨찾기 등록
    @PostMapping("/favorites")
    public ResponseEntity<Map<String, Object>> addFavorite(
            @RequestHeader(value = "user-id", defaultValue = "defaultUser") String userId,
            @RequestBody Map<String, Long> request) {
        
        try {
            Long caseId = request.get("caseId");
            if (caseId == null) {
                Map<String, Object> errorResponse = new HashMap<>();
                errorResponse.put("success", false);
                errorResponse.put("message", "사례 ID가 필요합니다.");
                
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(errorResponse);
            }
            
            AccidentCaseFavorite favorite = accidentCaseService.addFavorite(userId, caseId);
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "즐겨찾기에 추가되었습니다.");
            Map<String, Object> data = new HashMap<>();
            data.put("caseId", caseId);
            data.put("addedAt", favorite.getCreatedAt().toString());
            response.put("data", data);
            
            return ResponseEntity.status(HttpStatus.CREATED).body(response);
        } catch (RuntimeException e) {
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("success", false);
            errorResponse.put("message", e.getMessage());
            
            if (e.getMessage().contains("이미 즐겨찾기")) {
                return ResponseEntity.status(HttpStatus.CONFLICT).body(errorResponse);
            } else if (e.getMessage().contains("찾을 수 없습니다")) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body(errorResponse);
            }
            
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorResponse);
        }
    }
    
    // 4. 업무상 제재/사고 사례 즐겨찾기 삭제
    @DeleteMapping("/favorites/{caseId}")
    public ResponseEntity<Map<String, Object>> removeFavorite(
            @RequestHeader(value = "user-id", defaultValue = "defaultUser") String userId,
            @PathVariable Long caseId) {
        
        try {
            accidentCaseService.removeFavorite(userId, caseId);
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "즐겨찾기에서 삭제되었습니다.");
            Map<String, Object> data = new HashMap<>();
            data.put("caseId", caseId);
            data.put("deletedAt", LocalDate.now().toString());
            response.put("data", data);
            
            return ResponseEntity.ok(response);
        } catch (RuntimeException e) {
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("success", false);
            errorResponse.put("message", e.getMessage());
            
            if (e.getMessage().contains("찾을 수 없습니다")) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body(errorResponse);
            }
            
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorResponse);
        }
    }
}