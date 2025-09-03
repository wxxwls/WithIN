package config;

import entity.AccidentCase;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import repository.AccidentCaseRepository;

import java.time.LocalDate;

@Component
public class DataInitializer implements CommandLineRunner {
    
    @Autowired
    private AccidentCaseRepository accidentCaseRepository;
    
    @Override
    public void run(String... args) throws Exception {
        // 테스트 데이터가 없을 때만 추가
        if (accidentCaseRepository.count() == 0) {
            AccidentCase case1 = new AccidentCase(
                "안전 수칙 미준수로 인한 사고",
                "작업장 안전수칙 미준수로 발생한 사고 사례",
                "안전사고",
                LocalDate.of(2024, 1, 15),
                "중대",
                "생산부"
            );
            accidentCaseRepository.save(case1);
            
            AccidentCase case2 = new AccidentCase(
                "개인정보 유출 사건",
                "직원의 부주의로 인한 고객 정보 유출",
                "정보보안",
                LocalDate.of(2024, 2, 20),
                "경미",
                "IT부"
            );
            accidentCaseRepository.save(case2);
            
            AccidentCase case3 = new AccidentCase(
                "회계 부정 사례",
                "경비 처리 과정에서의 부정행위",
                "재무",
                LocalDate.of(2024, 3, 10),
                "중대",
                "재무부"
            );
            accidentCaseRepository.save(case3);
            
            System.out.println("테스트 데이터가 초기화되었습니다.");
        }
    }
}