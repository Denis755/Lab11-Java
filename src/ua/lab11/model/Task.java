package ua.lab11.model;

public record Task(int id, String description, int employeeId,
                   String employeeName) {
}
