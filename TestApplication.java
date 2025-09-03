import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import java.util.*;
import java.time.LocalDate;

@SpringBootApplication
@RestController
@RequestMapping("/api/accident-cases")
public class TestApplication {
    
    // Mock 데이터
    private static List<AccidentCase> cases = new ArrayList<>();
    private static Map<String, List<Long>> userFavorites = new HashMap<>();
    
    static {
        cases.add(new AccidentCase(1L, "안전 수칙 미준수로 인한 사고", 
            "작업장 안전수칙 미준수로 발생한 사고 사례", "안전사고", 
            LocalDate.of(2024, 1, 15), "중대", "생산부"));
        cases.add(new AccidentCase(2L, "개인정보 유출 사건", 
            "직원의 부주의로 인한 고객 정보 유출", "정보보안", 
            LocalDate.of(2024, 2, 20), "경미", "IT부"));
        cases.add(new AccidentCase(3L, "회계 부정 사례", 
            "경비 처리 과정에서의 부정행위", "재무", 
            LocalDate.of(2024, 3, 10), "중대", "재무부"));
    }
    
    public static void main(String[] args) {
        SpringApplication.run(TestApplication.class, args);
        System.out.println("\n========================================");
        System.out.println("서버가 시작되었습니다!");
        System.out.println("포트: 8080");
        System.out.println("테스트 데이터가 초기화되었습니다.");
        System.out.println("========================================\n");
    }
    
    // 1. 사고 사례 검색
    @GetMapping("/search")
    public ResponseEntity<Map<String, Object>> searchCases(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String category,
            @RequestParam(required = false) String severity,
            @RequestParam(required = false) String department) {
        
        List<AccidentCase> results = new ArrayList<>(cases);
        
        if (keyword != null && !keyword.isEmpty()) {
            results.removeIf(c -> !c.title.contains(keyword) && !c.description.contains(keyword));
        }
        if (category != null && !category.isEmpty()) {
            results.removeIf(c -> !c.category.equals(category));
        }
        if (severity != null && !severity.isEmpty()) {
            results.removeIf(c -> !c.severity.equals(severity));
        }
        if (department != null && !department.isEmpty()) {
            results.removeIf(c -> !c.department.equals(department));
        }
        
        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("data", results);
        response.put("total", results.size());
        
        return ResponseEntity.ok(response);
    }
    
    // 2. 즐겨찾기 조회
    @GetMapping("/favorites")
    public ResponseEntity<Map<String, Object>> getFavorites(
            @RequestHeader(value = "user-id", defaultValue = "user123") String userId) {
        
        List<Long> favoriteIds = userFavorites.getOrDefault(userId, new ArrayList<>());
        List<AccidentCase> favorites = cases.stream()
            .filter(c -> favoriteIds.contains(c.id))
            .toList();
        
        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("data", favorites);
        response.put("total", favorites.size());
        
        return ResponseEntity.ok(response);
    }
    
    // 3. 즐겨찾기 추가
    @PostMapping("/favorites")
    public ResponseEntity<Map<String, Object>> addFavorite(
            @RequestHeader(value = "user-id", defaultValue = "user123") String userId,
            @RequestBody Map<String, Long> request) {
        
        Long caseId = request.get("caseId");
        
        if (caseId == null) {
            Map<String, Object> error = new HashMap<>();
            error.put("success", false);
            error.put("message", "사례 ID가 필요합니다.");
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(error);
        }
        
        boolean caseExists = cases.stream().anyMatch(c -> c.id.equals(caseId));
        if (!caseExists) {
            Map<String, Object> error = new HashMap<>();
            error.put("success", false);
            error.put("message", "해당 사례를 찾을 수 없습니다.");
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(error);
        }
        
        List<Long> favorites = userFavorites.computeIfAbsent(userId, k -> new ArrayList<>());
        
        if (favorites.contains(caseId)) {
            Map<String, Object> error = new HashMap<>();
            error.put("success", false);
            error.put("message", "이미 즐겨찾기에 추가된 사례입니다.");
            return ResponseEntity.status(HttpStatus.CONFLICT).body(error);
        }
        
        favorites.add(caseId);
        
        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("message", "즐겨찾기에 추가되었습니다.");
        Map<String, Object> data = new HashMap<>();
        data.put("caseId", caseId);
        data.put("addedAt", LocalDate.now().toString());
        response.put("data", data);
        
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }
    
    // 4. 즐겨찾기 삭제
    @DeleteMapping("/favorites/{caseId}")
    public ResponseEntity<Map<String, Object>> removeFavorite(
            @RequestHeader(value = "user-id", defaultValue = "user123") String userId,
            @PathVariable Long caseId) {
        
        List<Long> favorites = userFavorites.get(userId);
        
        if (favorites == null || !favorites.contains(caseId)) {
            Map<String, Object> error = new HashMap<>();
            error.put("success", false);
            error.put("message", "즐겨찾기에서 해당 사례를 찾을 수 없습니다.");
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(error);
        }
        
        favorites.remove(caseId);
        
        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("message", "즐겨찾기에서 삭제되었습니다.");
        Map<String, Object> data = new HashMap<>();
        data.put("caseId", caseId);
        data.put("deletedAt", LocalDate.now().toString());
        response.put("data", data);
        
        return ResponseEntity.ok(response);
    }
    
    // AccidentCase 내부 클래스
    static class AccidentCase {
        public Long id;
        public String title;
        public String description;
        public String category;
        public LocalDate date;
        public String severity;
        public String department;
        
        public AccidentCase(Long id, String title, String description, String category,
                           LocalDate date, String severity, String department) {
            this.id = id;
            this.title = title;
            this.description = description;
            this.category = category;
            this.date = date;
            this.severity = severity;
            this.department = department;
        }
    }
}