package ua.service;

import ua.model.User;
import ua.exceptions.InvalidDataException;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class FileReaderService {

    /**
     * Зчитує користувачів з текстового файлу
     * Формат кожного рядка:
     * Ім'я;Email;Рік-Місяць-День
     */
    public List<User> readUsersFromFile(String filePath) throws InvalidDataException {
        List<User> users = new ArrayList<>();

        try (BufferedReader reader = new BufferedReader(new FileReader(filePath))) {
            String line;
            while ((line = reader.readLine()) != null) {
                String[] parts = line.split(";");
                if (parts.length != 3) {
                    throw new InvalidDataException("Incorrect string format: " + line);
                }

                String name = parts[0].trim();
                String email = parts[1].trim();
                LocalDate date = LocalDate.parse(parts[2].trim());

                users.add(new User(name, email, date));
            }
        } catch (IOException e) {
            throw new InvalidDataException("File reading error: " + e.getMessage(), e);
        } catch (Exception e) {
            throw new InvalidDataException("Unknown error while reading users", e);
        }

        return users;
    }
}
