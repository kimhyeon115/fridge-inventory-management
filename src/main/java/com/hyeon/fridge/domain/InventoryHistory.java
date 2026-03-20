package com.hyeon.fridge.domain;

import jakarta.persistence.*;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.AccessLevel;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;
import java.time.LocalDateTime;

@Entity
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@EntityListeners(AuditingEntityListener.class) // 생성 시간을 자동으로 기록하기 위해 필요
public class InventoryHistory {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", columnDefinition = "BIGINT COMMENT '이력 ID'")
    private Long id;

    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "ingredient_id", nullable = false, columnDefinition = "BIGINT COMMENT '자재 ID'")
    private Ingredient ingredient;

    
    @Enumerated(EnumType.STRING)
    @Column(name = "type", nullable = false, columnDefinition = "VARCHAR(10) COMMENT '이력 타입'")
    private HistoryType type; // IN(입고), OUT(출고), MOVE(이동), ADJ(조정)

    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "from_storage_id", columnDefinition = "BIGINT COMMENT '이전 보관소 ID'")
    private Storage fromStorage;

    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "to_storage_id", columnDefinition = "BIGINT COMMENT '현재 보관소 ID'")
    private Storage toStorage;

    
    @Column(name = "change_quantity", nullable = false, columnDefinition = "DOUBLE COMMENT '변동 수량'")
    private Double changeQuantity;
    
    
    @Column(name = "remark", columnDefinition = "VARCHAR(255) DEFAULT '' COMMENT '비고'")
    private String remark = "";

    
    @CreatedDate
    @Column(name = "created_at", updatable = false, nullable = false, 
    		columnDefinition = "DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '등록일시'")
    private LocalDateTime createdAt;

    
    @Builder
    public InventoryHistory(Ingredient ingredient, HistoryType type, Storage fromStorage, 
                            Storage toStorage, Double changeQuantity, String remark) {
        this.ingredient = ingredient;
        this.type = type;
        this.fromStorage = fromStorage;
        this.toStorage = toStorage;
        this.changeQuantity = changeQuantity;
        this.remark = remark;
    }
    
}
