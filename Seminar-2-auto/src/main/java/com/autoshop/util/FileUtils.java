package com.autoshop.util;

import javafx.stage.FileChooser;
import javafx.stage.Stage;

import java.io.File;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class FileUtils {

    private static final DateTimeFormatter FILE_DATE_FORMATTER =
            DateTimeFormatter.ofPattern("yyyy-MM-dd-HH-mm-ss");

    public static String generateFileName(String prefix, String extension) {
        String timestamp = LocalDateTime.now().format(FILE_DATE_FORMATTER);
        return String.format("%s-%s.%s", prefix, timestamp, extension);
    }

    public static File showSaveDialog(Stage stage, String title, String initialFileName) {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle(title);
        fileChooser.setInitialFileName(initialFileName);

        // Устанавливаем фильтры расширений
        FileChooser.ExtensionFilter txtFilter = new FileChooser.ExtensionFilter(
                "Текстовые файлы (*.txt)", "*.txt");
        FileChooser.ExtensionFilter jsonFilter = new FileChooser.ExtensionFilter(
                "JSON файлы (*.json)", "*.json");
        FileChooser.ExtensionFilter allFilter = new FileChooser.ExtensionFilter(
                "Все файлы", "*.*");

        fileChooser.getExtensionFilters().addAll(txtFilter, jsonFilter, allFilter);

        return fileChooser.showSaveDialog(stage);
    }

    public static File showOpenDialog(Stage stage, String title) {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle(title);

        // Устанавливаем фильтры расширений
        FileChooser.ExtensionFilter txtFilter = new FileChooser.ExtensionFilter(
                "Текстовые файлы (*.txt)", "*.txt");
        FileChooser.ExtensionFilter jsonFilter = new FileChooser.ExtensionFilter(
                "JSON файлы (*.json)", "*.json");
        FileChooser.ExtensionFilter allFilter = new FileChooser.ExtensionFilter(
                "Все файлы", "*.*");

        fileChooser.getExtensionFilters().addAll(txtFilter, jsonFilter, allFilter);

        return fileChooser.showOpenDialog(stage);
    }

    public static boolean isJsonFile(File file) {
        return file != null && file.getName().toLowerCase().endsWith(".json");
    }

    public static boolean isTxtFile(File file) {
        return file != null && (file.getName().toLowerCase().endsWith(".txt") ||
                !file.getName().toLowerCase().endsWith(".json"));
    }
}