package com.library.entity;

import java.math.BigDecimal;
import java.util.Date;

public class Fine {
    private Long id;
    private Long borrowRecordId;
    private BigDecimal amount;
    private Date createTime;
    private boolean paid;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getBorrowRecordId() { return borrowRecordId; }
    public void setBorrowRecordId(Long borrowRecordId) { this.borrowRecordId = borrowRecordId; }
    public BigDecimal getAmount() { return amount; }
    public void setAmount(BigDecimal amount) { this.amount = amount; }
    public Date getCreateTime() { return createTime; }
    public void setCreateTime(Date createTime) { this.createTime = createTime; }
    public boolean isPaid() { return paid; }
    public void setPaid(boolean paid) { this.paid = paid; }
}
