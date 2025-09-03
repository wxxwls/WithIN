package entity;

import javax.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "accident_case_favorites",
       uniqueConstraints = @UniqueConstraint(columnNames = {"user_id", "case_id"}))
public class AccidentCaseFavorite {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(name = "user_id", nullable = false)
    private String userId;
    
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "case_id", nullable = false)
    private AccidentCase accidentCase;
    
    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;
    
    // 생성자
    public AccidentCaseFavorite() {
        this.createdAt = LocalDateTime.now();
    }
    
    public AccidentCaseFavorite(String userId, AccidentCase accidentCase) {
        this.userId = userId;
        this.accidentCase = accidentCase;
        this.createdAt = LocalDateTime.now();
    }
    
    // Getter and Setter
    public Long getId() {
        return id;
    }
    
    public void setId(Long id) {
        this.id = id;
    }
    
    public String getUserId() {
        return userId;
    }
    
    public void setUserId(String userId) {
        this.userId = userId;
    }
    
    public AccidentCase getAccidentCase() {
        return accidentCase;
    }
    
    public void setAccidentCase(AccidentCase accidentCase) {
        this.accidentCase = accidentCase;
    }
    
    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
    
    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
}