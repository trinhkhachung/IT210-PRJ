package com.example.demoprj.entity;

public enum PaymentMethod {
    CARD("Thẻ Ngân hàng"),
    WALLET("Ví Điện tử"),
    CASH("Tiền Mặt");

    private final String displayName;

    PaymentMethod(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}

