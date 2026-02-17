package org.example.sablonpractic.domain;

import java.time.LocalDateTime;

/**
 * Sample entity - rename and adapt fields for your exam requirements.
 * Examples: Product, Room, Order, User, Driver, etc.
 */
public class Item extends Entity<Integer> {
    private String name;
    private Double price;
    private Status status;
    private LocalDateTime createdDate;

    public Item() {
    }

    public Item(Integer id, String name, Double price, Status status, LocalDateTime createdDate) {
        setId(id);
        this.name = name;
        this.price = price;
        this.status = status;
        this.createdDate = createdDate;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public Double getPrice() {
        return price;
    }

    public void setPrice(Double price) {
        this.price = price;
    }

    public Status getStatus() {
        return status;
    }

    public void setStatus(Status status) {
        this.status = status;
    }

    public LocalDateTime getCreatedDate() {
        return createdDate;
    }

    public void setCreatedDate(LocalDateTime createdDate) {
        this.createdDate = createdDate;
    }

    @Override
    public String toString() {
        return "Item{id=" + getId() + ", name='" + name + "', price=" + price +
                ", status=" + status + ", createdDate=" + createdDate + "}";
    }
}
