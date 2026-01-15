package com.yourname.speedreader.display;

import javafx.application.Application;
import javafx.application.Platform;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.text.*;
import javafx.stage.FileChooser;
import javafx.stage.Stage;

import java.io.File;
import java.nio.file.Files;
import java.util.Iterator;
import java.util.stream.Stream;

import com.yourname.speedreader.domain.ReadingUnit;
import com.yourname.speedreader.domain.ReadingUnitFactory;
import com.yourname.speedreader.domain.Token;
import com.yourname.speedreader.parsing.WordTokenizer;
import com.yourname.speedreader.scheduling.ReadingScheduler;

public class SpeedReaderApp extends Application {

    private enum ReaderState {
        STOPPED,
        PLAYING,
        PAUSED,
    }

    private static final String PLAY_ICON = "▶";
    private static final String PAUSE_ICON = "⏸";
    private ReaderState readerState;

    private VBox root;
    private ComboBox<Integer> wpmComboBox;

    private ReadingScheduler scheduler;
    private ReadingUnitFactory factory;

    private StackPane wordPane;
    private Text leftText;
    private Text centerText;
    private Text rightText;
    private Font wordFont;

    @Override
    public void start(Stage stage) {

        // initialize reader state
        readerState = ReaderState.STOPPED;

        // Word pane
        wordPane = createWordPane();

        // Buttons
        Button loadBtn = new Button("Load File");
        Button readerToggle = new Button(PLAY_ICON);
        readerToggle.setFont(Font.font(36));

        // WPM dropdown
        wpmComboBox = new ComboBox<>();
        // populate with different values for wpm
        for (int wpm = 50; wpm <= 1000; wpm += 50) wpmComboBox.getItems().add(wpm);
        wpmComboBox.setValue(300);     // default
        wpmComboBox.setOnAction(e -> { // update value
            if (factory != null) factory.setWpm(wpmComboBox.getValue()); 
        });

        // build root scene
        root = new VBox(20, loadBtn, wordPane, readerToggle, new Label("WPM:"), wpmComboBox);
        root.setStyle("-fx-padding:40; -fx-alignment:center;");
        Scene scene = new Scene(root, 700, 400);
        stage.setScene(scene);
        stage.setTitle("Speed Reader");
        stage.show();

        // Load file action
        loadBtn.setOnAction(e -> loadFile(stage));

        // Set reader toggle action
        readerToggle.setOnAction(e -> toggleReader(readerToggle));

        // gracefully end program
        stage.setOnCloseRequest(event -> {
            if (scheduler != null) scheduler.stop(); // stop background thread
            Platform.exit();
            System.exit(0);
        });
    }

    private void loadFile(Stage stage) {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Select Text File");
        fileChooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("Text Files", "*.txt"));
        File selectedFile = fileChooser.showOpenDialog(stage);

        if (selectedFile != null) {
            try {
                Stream<String> lines = Files.lines(selectedFile.toPath()); // lazy streaming
                WordTokenizer tokenizer = new WordTokenizer();
                Iterator<Token> tokenIterator = tokenizer.tokenize(lines);

                factory = new ReadingUnitFactory(wpmComboBox.getValue());

                scheduler = new ReadingScheduler(tokenIterator, factory, this::displayWord);
            } catch (Exception ex) {
                ex.printStackTrace();
            }
        }
    }

    // Display word with ORP highlighting
    private void displayWord(ReadingUnit unit) {
        Platform.runLater(() -> {
            String word = unit.getContent();
            int orp = unit.getORPIndex();
            
            String left = word.substring(0, orp);
            String center = String.valueOf(word.charAt(orp));
            String right = word.substring(orp + 1);

            leftText.setText(left);
            centerText.setText(center);
            rightText.setText(right);
            
            // Measure widths after text is set
            double leftWidth = leftText.getLayoutBounds().getWidth();
            double centerWidth = centerText.getLayoutBounds().getWidth();
            double rightWidth = rightText.getLayoutBounds().getWidth();

            // Keep ORP fixed at center
            centerText.setTranslateX(0);
            leftText.setTranslateX(-centerWidth / 2 - leftWidth / 2);
            rightText.setTranslateX(centerWidth / 2 + rightWidth / 2);
        });
    }

    private void toggleReader(Button readerToggle) {
        switch (readerState) {
            case STOPPED -> {
                scheduler.start();
                readerState = ReaderState.PLAYING;
                readerToggle.setText(PAUSE_ICON);
            }
            case PLAYING -> {
                scheduler.pause();
                readerState = ReaderState.PAUSED;
                readerToggle.setText(PLAY_ICON);
            }
            case PAUSED -> {
                scheduler.resume();
                readerState = ReaderState.PLAYING;
                readerToggle.setText(PAUSE_ICON);
            }
        }
    }

    private StackPane createWordPane() {
        wordFont = Font.font("Monospaced", 50);

        leftText = new Text("");
        centerText = new Text("");
        rightText = new Text("");

        leftText.setFont(wordFont);
        centerText.setFont(wordFont);
        rightText.setFont(wordFont);

        centerText.setFill(javafx.scene.paint.Color.RED);

        StackPane pane = new StackPane(leftText, centerText, rightText);
        pane.setPrefHeight(120);
        pane.setMinWidth(700);
        pane.setStyle("-fx-border-color: lightgray; -fx-border-width: 1;");

        return pane;
    }

    public static void main(String[] args) {
        launch();
    }
}
