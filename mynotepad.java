/**
 * ITEC 3150 - Spring 2026
 * MyFirstNotepad
 */

import javafx.application.Application;
import javafx.embed.swing.SwingFXUtils;
import javafx.geometry.Insets;
import javafx.scene.Cursor;
import javafx.scene.Scene;
import javafx.scene.SnapshotParameters;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.image.WritableImage;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.stage.FileChooser;
import javafx.stage.Stage;

import javax.imageio.ImageIO;
import java.io.*;

public class mynotepad extends Application {

    private File currentFile = null;
    private boolean drawingMode = false;

    public static void main(String[] args) {
        launch(args);
    }

    @Override
    public void start(Stage stage) {
        Button openButton = new Button("Open");
        Button saveButton = new Button("Save");
        Button wordCountButton = new Button("Word Count");
        Button switchButton = new Button("Switch to Drawing");
        Button saveDrawingButton = new Button("Save Drawing");
        Button clearButton = new Button("Clear");

        TextArea textArea = new TextArea();
        textArea.setWrapText(true);
        textArea.setPrefHeight(350);

        Label messageLabel = new Label("Text Mode");

        Canvas canvas = new Canvas(570, 350);
        GraphicsContext gc = canvas.getGraphicsContext2D();

        // white background
        gc.setFill(Color.WHITE);
        gc.fillRect(0, 0, canvas.getWidth(), canvas.getHeight());

        // black drawing color
        gc.setStroke(Color.BLACK);
        gc.setLineWidth(2);

        // make the cursor look usable on the canvas
        canvas.setCursor(Cursor.CROSSHAIR);

        final double[] lastX = new double[1];
        final double[] lastY = new double[1];

        canvas.addEventHandler(MouseEvent.MOUSE_PRESSED, e -> {
            if (drawingMode) {
                lastX[0] = e.getX();
                lastY[0] = e.getY();

                // small dot when user just clicks once
                gc.strokeLine(lastX[0], lastY[0], lastX[0], lastY[0]);
            }
        });

        canvas.addEventHandler(MouseEvent.MOUSE_DRAGGED, e -> {
            if (drawingMode) {
                gc.strokeLine(lastX[0], lastY[0], e.getX(), e.getY());
                lastX[0] = e.getX();
                lastY[0] = e.getY();
            }
        });

        VBox root = new VBox(10);
        root.setPadding(new Insets(15));

        HBox buttonBox = new HBox(10);
        buttonBox.getChildren().addAll(openButton, saveButton, wordCountButton, switchButton, saveDrawingButton, clearButton);

        root.getChildren().addAll(buttonBox, textArea, messageLabel);

        openButton.setOnAction(e -> {
            if (drawingMode) {
                messageLabel.setText("Open only works in Text Mode");
                return;
            }

            FileChooser fileChooser = new FileChooser();
            fileChooser.setTitle("Open Text File");
            fileChooser.getExtensionFilters().add(
                    new FileChooser.ExtensionFilter("Text Files", "*.txt", "*.java", "*.csv")
            );

            File selectedFile = fileChooser.showOpenDialog(stage);

            if (selectedFile != null) {
                try {
                    BufferedReader reader = new BufferedReader(new FileReader(selectedFile));
                    StringBuilder content = new StringBuilder();
                    String line = reader.readLine();

                    while (line != null) {
                        content.append(line).append("\n");
                        line = reader.readLine();
                    }

                    reader.close();

                    textArea.setText(content.toString());
                    currentFile = selectedFile;
                    messageLabel.setText("Opened: " + selectedFile.getName());

                } catch (IOException ex) {
                    messageLabel.setText("Error reading file");
                }
            }
        });

        saveButton.setOnAction(e -> {
            if (drawingMode) {
                messageLabel.setText("Use Save Drawing in Drawing Mode");
                return;
            }

            try {
                if (currentFile == null) {
                    FileChooser fileChooser = new FileChooser();
                    fileChooser.setTitle("Save File");
                    fileChooser.getExtensionFilters().add(
                            new FileChooser.ExtensionFilter("Text Files", "*.txt")
                    );

                    File fileToSave = fileChooser.showSaveDialog(stage);

                    if (fileToSave != null) {
                        currentFile = fileToSave;
                    }
                }

                if (currentFile != null) {
                    BufferedWriter writer = new BufferedWriter(new FileWriter(currentFile));
                    writer.write(textArea.getText());
                    writer.close();
                    messageLabel.setText("Saved: " + currentFile.getName());
                }

            } catch (IOException ex) {
                messageLabel.setText("Error saving file");
            }
        });

        wordCountButton.setOnAction(e -> {
            if (drawingMode) {
                messageLabel.setText("Word count only works in Text Mode");
                return;
            }

            String text = textArea.getText().trim();

            if (text.equals("")) {
                messageLabel.setText("Word Count: 0");
            } else {
                // counts groups of letters/numbers with optional apostrophes
                String[] words = text.split("[^a-zA-Z0-9']+");
                int count = 0;

                for (int i = 0; i < words.length; i++) {
                    if (!words[i].equals("")) {
                        count = count + 1;
                    }
                }

                messageLabel.setText("Word Count: " + count);
            }
        });

        switchButton.setOnAction(e -> {
            if (!drawingMode) {
                root.getChildren().remove(textArea);
                root.getChildren().add(1, canvas);
                drawingMode = true;
                switchButton.setText("Switch to Text");
                messageLabel.setText("Drawing Mode");
            } else {
                root.getChildren().remove(canvas);
                root.getChildren().add(1, textArea);
                drawingMode = false;
                switchButton.setText("Switch to Drawing");
                messageLabel.setText("Text Mode");
            }
        });

        saveDrawingButton.setOnAction(e -> {
            if (!drawingMode) {
                messageLabel.setText("Switch to Drawing Mode first");
                return;
            }

            FileChooser fileChooser = new FileChooser();
            fileChooser.setTitle("Save Drawing");
            fileChooser.getExtensionFilters().add(
                    new FileChooser.ExtensionFilter("PNG Image", "*.png")
            );

            File file = fileChooser.showSaveDialog(stage);

            if (file != null) {
                try {
                    WritableImage image = canvas.snapshot(new SnapshotParameters(), null);
                    ImageIO.write(SwingFXUtils.fromFXImage(image, null), "png", file);
                    messageLabel.setText("Drawing saved: " + file.getName());
                } catch (IOException ex) {
                    messageLabel.setText("Error saving drawing");
                }
            }
        });

        clearButton.setOnAction(e -> {
            if (drawingMode) {
                gc.setFill(Color.WHITE);
                gc.fillRect(0, 0, canvas.getWidth(), canvas.getHeight());
                gc.setStroke(Color.BLACK);
                messageLabel.setText("Canvas cleared");
            } else {
                textArea.clear();
                messageLabel.setText("Text cleared");
            }
        });

        Scene scene = new Scene(root, 700, 500);

        stage.setTitle("Amir Hamza's Notepad!");
        stage.setScene(scene);
        stage.show();
    }
}