package com.yourname.speedreader.domain;

public class Token {
    private final String text;
    private final TokenType type;

    public Token(String text, TokenType type) {
        this.text = text;
        this.type = type;
    }

    public String text() {
        return this.text;
    }

    public TokenType type() {
        return this.type;
    }
}