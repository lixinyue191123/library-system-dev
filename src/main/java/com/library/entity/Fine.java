package com.library.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 罚款记录（对应类图 Fine）
 */
@Entity
@Table(name = "fine")
public class Fine {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // 对应借阅记录（类图 recordId）
    @OneToOne
    @JoinColumn(name = "borrow_record_id")
    private BorrowRecord borrowRecord;

    // 冗余读者 ID（类图 userId）
    private Long userId;

    private String reason;
    private BigDecimal amount;
    private LocalDateTime payTime;
    private String status;      // 未缴纳 / 已缴纳 / 已减免
    private String remark;

    public Fine() {
    }

    @PrePersist
    public void prePersist() {
        if (status == null || status.trim().isEmpty()) status = "未缴纳";
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public BorrowRecord getBorrowRecord() { return borrowRecord; }
    public void setBorrowRecord(BorrowRecord borrowRecord) { this.borrowRecord = borrowRecord; }
    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }
    public String getReason() { return reason; }
    public void setReason(String reason) { this.reason = reason; }
    public BigDecimal getAmount() { return amount; }
    public void setAmount(BigDecimal amount) { this.amount = amount; }
    public LocalDateTime getPayTime() { return payTime; }
    public void setPayTime(LocalDateTime payTime) { this.payTime = payTime; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public String getRemark() { return remark; }
    public void setRemark(String remark) { this.remark = remark; }
}
