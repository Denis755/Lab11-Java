package ua.lab11.model;

public record Employee(int id, String lastName, String firstName,
                       String position, int departmentId,
                       String departmentName) {

    public String fullName() {
        return lastName + " " + firstName;
    }
}
