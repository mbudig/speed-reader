package com.yourname.speedreader.scheduling;

import java.util.Iterator;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.function.Consumer;

import com.yourname.speedreader.domain.ReadingUnit;
import com.yourname.speedreader.domain.ReadingUnitFactory;
import com.yourname.speedreader.domain.Token;
import com.yourname.speedreader.domain.TokenType;

public class ReadingScheduler {
    private final Iterator<Token> tokenIterator;
    private final ReadingUnitFactory factory;
    private final Consumer<ReadingUnit> displayCallback;
    private volatile boolean paused = false;
    private volatile boolean stopped = false;
    private final ExecutorService executor = Executors.newSingleThreadExecutor();

    public ReadingScheduler(Iterator<Token> tokenIterator, ReadingUnitFactory factory, Consumer<ReadingUnit> displayCallback) {
        this.tokenIterator = tokenIterator;
        this.factory = factory;
        this.displayCallback = displayCallback;
    }

    public void start() {
        stopped = false;
        executor.submit(this::run);
    }

    private void run() {
        while (tokenIterator.hasNext() && !stopped) {
            if (paused) {
                try { Thread.sleep(50); } catch (InterruptedException ignored) {}
                continue;
            }

            // pull next token
            Token token = tokenIterator.next();              

            // only process tokens that are not EOF
            if (token.type() != TokenType.EOF) {
                ReadingUnit unit = factory.fromToken(token);// create ReadingUnit
                displayCallback.accept(unit);               // display word

                try { Thread.sleep(unit.getDurationMs()); } catch (InterruptedException ignored) {}
            }
        }
    }

    public void pause() { paused = true; }
    public void resume() { paused = false; }
    public void stop() { 
        stopped = true;
        executor.shutdownNow();
    }
}
