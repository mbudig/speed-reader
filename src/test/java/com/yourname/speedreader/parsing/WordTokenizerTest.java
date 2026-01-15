package com.yourname.speedreader.parsing;

import com.yourname.speedreader.domain.Token;
import com.yourname.speedreader.domain.TokenType;
import org.junit.jupiter.api.Test;

import java.util.Iterator;
import java.util.List;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;

public class WordTokenizerTest {

    // helper method to tokenize lines of Strings
    private List<Token> tokenize(String... lines) {
        WordTokenizer tokenizer = new WordTokenizer();
        Iterator<Token> iterator = tokenizer.tokenize(Stream.of(lines));

        return Stream
                .iterate(iterator, Iterator::hasNext, it -> it)
                .map(Iterator::next)
                .toList();
    }

    @Test
    void tokenizesSimpleWords() {
        List<Token> tokens = tokenize("Hello world");

        assertEquals(3, tokens.size());

        assertEquals("Hello", tokens.get(0).text());
        assertEquals(TokenType.WORD, tokens.get(0).type());

        assertEquals("world", tokens.get(1).text());
        assertEquals(TokenType.WORD, tokens.get(1).type());

        assertEquals(TokenType.EOF, tokens.get(2).type());
    }

    @Test
    void leavesPunctuation() {
        List<Token> tokens = tokenize("Hello, world!");

        assertEquals("Hello,", tokens.get(0).text());
        assertEquals("world!", tokens.get(1).text());
    }

    @Test
    void ignoresExtraWhitespace() {
        List<Token> tokens = tokenize("This   is   fast");

        assertEquals(4, tokens.size()); // 3 words + EOF

        assertEquals("This", tokens.get(0).text());
        assertEquals("is", tokens.get(1).text());
        assertEquals("fast", tokens.get(2).text());
    }
@Test
    void ignoresEmptyLines() {
        List<Token> tokens = tokenize("", "   ", "Hello");

        assertEquals(2, tokens.size());

        assertEquals("Hello", tokens.get(0).text());
        assertEquals(TokenType.EOF, tokens.get(1).type());
    }

    @Test
    void preservesApostrophes() {
        List<Token> tokens = tokenize("don't stop");
    
        assertEquals("don't", tokens.get(0).text());
        assertEquals("stop", tokens.get(1).text());
    }

    @Test
    void emitsSingleEndToken() {
        List<Token> tokens = tokenize("Hello");

        long endCount = tokens.stream()
                .filter(t -> t.type() == TokenType.EOF)
                .count();

        assertEquals(1, endCount);
    }
}
