package com.yourname.speedreader.parsing;

import com.yourname.speedreader.domain.Token;
import com.yourname.speedreader.domain.TokenType;

import java.util.Iterator;
import java.util.NoSuchElementException;
import java.util.Queue;
import java.util.ArrayDeque;
import java.util.stream.Stream;

public class WordTokenizer implements Tokenizer {

    @Override
    public Iterator<Token> tokenize(Stream<String> lines) {
        Iterator<String> lineIterator = lines.iterator();
        Queue<Token> buffer = new ArrayDeque<>();

        return new Iterator<Token>() {

            private boolean finished = false;

            @Override
            public boolean hasNext() {
                if (!buffer.isEmpty()) return true;
                if (finished) return false;

                fillBuffer();
                return !buffer.isEmpty();
            }

            @Override
            public Token next() {
                if (!hasNext()) throw new NoSuchElementException();
                return buffer.poll();
            }

            private void fillBuffer() {
                while (buffer.isEmpty() && lineIterator.hasNext()) {
                    String line = lineIterator.next();
                    tokenizeLine(line);
                }

                // if buffer is empty and there are no more words, signal end of file
                if (buffer.isEmpty() && !finished && !lineIterator.hasNext()) {
                    buffer.add(new Token("", TokenType.EOF));
                    finished = true;
                }
            }

            private void tokenizeLine(String line) {
                // split on whitespace
                String[] words = line.split("\\s+");

                // tokenize raw words and add to buffer
                // this includes punctutaion
                for (String raw : words) {
                    if (!raw.isEmpty()) {
                        buffer.add(new Token(raw, TokenType.WORD));
                    }
                }
            }
        };
    }
}
