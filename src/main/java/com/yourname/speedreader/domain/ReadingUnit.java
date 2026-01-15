package com.yourname.speedreader.domain;

public class ReadingUnit {
    private final String content;
    private final long durationMs;
    private final int orpIndex;

    public ReadingUnit(String content, long durationMs) {
        this.content = content;
        this.durationMs = durationMs;
        this.orpIndex = calculateORP(content);
    }

    private int calculateORP(String word) {
        // Ignore leading punctuation for ORP calculation
        int start = 0;
        while (start < word.length() && !Character.isLetterOrDigit(word.charAt(start))) start++;

        // Ignore trailing punctuation as well
        int end = word.length() - 1;
        while (end >= 0 && !Character.isLetterOrDigit(word.charAt(end))) end--;

        int length = Math.max(1, end - start + 1);
        int orp = (int) Math.floor(0.4 * length);

        return start + orp;
    }

    public String getContent() { return content; }
    public long getDurationMs() { return durationMs; }
    public int getORPIndex() { return orpIndex; }
}
