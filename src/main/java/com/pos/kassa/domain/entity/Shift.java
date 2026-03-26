package com.pos.kassa.domain.entity;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "cash_sessions")
@Getter @Setter
@NoArgsConstructor @AllArgsConstructor
@Builder
public class Shift {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "cashier_id", nullable = false)
    private User cashier;

    @Column(name = "terminal_id", length = 50)
    private String terminalId;

    @Column(name = "open_amount", precision = 12, scale = 2)
    @Builder.Default
    private BigDecimal openAmount = BigDecimal.ZERO;

    @Column(name = "close_amount", precision = 12, scale = 2)
    private BigDecimal closeAmount;

    @Column(name = "total_sales", precision = 12, scale = 2)
    @Builder.Default
    private BigDecimal totalSales = BigDecimal.ZERO;

    @Column(name = "total_cash", precision = 12, scale = 2)
    @Builder.Default
    private BigDecimal totalCash = BigDecimal.ZERO;

    @Column(name = "shift_letter", length = 5)
    private String shiftLetter;

    @Column(name = "opened_at")
    private LocalDateTime openedAt;

    @Column(name = "closed_at")
    private LocalDateTime closedAt;

    @Enumerated(EnumType.STRING)
    @Column(length = 20)
    @Builder.Default
    private ShiftStatus status = ShiftStatus.OPEN;

    @PrePersist
    protected void onCreate() {
        if (openedAt == null) {
            openedAt = LocalDateTime.now();
        }
    }

    public boolean isOpen() {
        return status == ShiftStatus.OPEN;
    }

    public enum ShiftStatus {
        OPEN, CLOSED
    }
}
