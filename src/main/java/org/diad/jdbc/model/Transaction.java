package org.diad.jdbc.model;

import java.math.BigDecimal;
import java.util.Date;

public class Transaction {
    private Long id;
    private Long fromUserId;
    private Long toUserId;
    private BigDecimal amount;
    private Date timestamp;
    private String description;

    public Transaction() {}

    public Transaction(Long id, Long fromUserId, Long toUserId, BigDecimal amount, Date timestamp, String description) {
        this.id = id;
        this.fromUserId = fromUserId;
        this.toUserId = toUserId;
        this.amount = amount;
        this.timestamp = timestamp;
        this.description = description;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getFromUserId() { return fromUserId; }
    public void setFromUserId(Long fromUserId) { this.fromUserId = fromUserId; }
    public Long getToUserId() { return toUserId; }
    public void setToUserId(Long toUserId) { this.toUserId = toUserId; }
    public BigDecimal getAmount() { return amount; }
    public void setAmount(BigDecimal amount) { this.amount = amount; }
    public Date getTimestamp() { return timestamp; }
    public void setTimestamp(Date timestamp) { this.timestamp = timestamp; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    @Override
    public String toString() {
        return "Transaction{id=" + id + ", fromUserId=" + fromUserId + ", toUserId=" + toUserId +
                ", amount=" + amount + ", timestamp=" + timestamp + ", description='" + description + "'}";
    }
}