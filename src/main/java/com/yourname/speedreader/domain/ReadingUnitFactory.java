package com.yourname.speedreader.domain;

public class ReadingUnitFactory {

    private int wpm;

    public ReadingUnitFactory(int wpm) {
        this.wpm = wpm;
    }

    public void setWpm(int wmp) {
        this.wpm = wmp;
    }

    public ReadingUnit fromToken(Token token) {
        if (token.type() != TokenType.WORD) {
            // for punctuation-only tokens
            return new ReadingUnit(token.text(), 0);
        }

        long baseMs = 60000 / wpm;
        long duration = baseMs;

        String text = token.text();

        // adjust for word length
        duration *= Math.max(1, text.length() / 5);

        // adjust for trailing punctuation
        char lastChar = text.charAt(text.length() - 1);
        switch (lastChar) {
            case ',' -> duration += 50;
            case '.', '!', '?' -> duration += 200;
        }

        return new ReadingUnit(text, duration);
    }
}

