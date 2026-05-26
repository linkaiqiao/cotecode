package com.example.notecode.model;

public enum CardType {
    INTERVIEW(0, "面试题"),
    ALGORITHM(1, "算法题"),
    BUG_RECORD(2, "Bug记录"),
    KNOWLEDGE(3, "知识点"),
    CODE_SNIPPET(4, "代码片段");

    private final int code;
    private final String description;

    CardType(int code, String description) {
        this.code = code;
        this.description = description;
    }

    public int getCode() {
        return code;
    }

    public String getDescription() {
        return description;
    }

    public static CardType fromCode(int code) {
        for (CardType type : values()) {
            if (type.code == code) {
                return type;
            }
        }
        return KNOWLEDGE;
    }
}
