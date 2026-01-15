package com.yourname.speedreader.parsing;

import java.util.Iterator;
import java.util.stream.Stream;

import com.yourname.speedreader.domain.Token;

public interface Tokenizer {
    Iterator<Token> tokenize(Stream<String> lines);
}