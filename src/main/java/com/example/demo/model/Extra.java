package com.example.demo.model;

import java.math.BigDecimal;

public class Extra {
    private Long extraId;
    private String name;
    private BigDecimal price;

    public Extra(String name, BigDecimal price) {
        this.name = name;
        this.price = price;
    }

    public String getName() { return name; }
    public BigDecimal getPrice() { return price; }

    public Long getId() { return extraId; }

    public void assignId(long id) {
        if (extraId != null) throw new IllegalStateException("ID already assigned");
        extraId = id;
    }

    @Override
    public boolean equals(Object other) {
        return this == other || (other instanceof Extra value
                && extraId != null && extraId.equals(value.extraId));
    }

    @Override public int hashCode() { return Extra.class.hashCode(); }
    @Override public String toString() { return "Extra #" + extraId; }
}
