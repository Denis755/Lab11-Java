package ua.lab11.app;

import java.io.IOException;
import java.nio.charset.Charset;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;
import java.util.Scanner;
import ua.lab11.dao.DepartmentDao;
import ua.lab11.dao.EmployeeDao;
import ua.lab11.dao.TaskDao;
import ua.lab11.db.ConnectionFactory;
import ua.lab11.model.Department;
import ua.lab11.model.Employee;
import ua.lab11.model.Task;

public final class Main {

    private static final String DEPARTMENT_ROW = "%-4s %-30s %-15s%n";
    private static final String EMPLOYEE_ROW = "%-4s %-20s %-10s %-20s %s%n";
    private static final String TASK_ROW = "%-4s %-50s %s%n";

    private final Scanner in;
    private final boolean echo;
    private final DepartmentDao departments;
    private final EmployeeDao employees;
    private final TaskDao tasks;

    private Main(Scanner in, Connection conn) {
        this.in = in;
        this.echo = System.console() == null
                || !System.console().isTerminal();
        this.departments = new DepartmentDao(conn);
        this.employees = new EmployeeDao(conn);
        this.tasks = new TaskDao(conn);
    }

    public static void main(String[] args) throws IOException {
        ConnectionFactory factory = ConnectionFactory.fromDefaultFile();
        Scanner in = new Scanner(System.in, stdinCharset());
        try (Connection conn = factory.getConnection()) {
            System.out.println("З'єднання встановлено: " + factory.url());
            new Main(in, conn).run();
        } catch (SQLException e) {
            System.out.println("Помилка бази даних: " + e.getMessage());
        }
    }

    private static Charset stdinCharset() {
        String name = System.getProperty("stdin.encoding");
        return name == null ? Charset.defaultCharset() : Charset.forName(name);
    }

    private void run() {
        while (true) {
            printMenu();
            String choice = readLine("Ваш вибір: ");
            if (choice == null || choice.equals("0")) {
                System.out.println("Завершення роботи");
                return;
            }
            try {
                execute(choice);
            } catch (SQLException e) {
                System.out.println("Помилка запиту: " + e.getMessage());
            }
        }
    }

    private void execute(String choice) throws SQLException {
        switch (choice) {
            case "1" -> printEmployees("Усі співробітники",
                    employees.findAll());
            case "2" -> printTasks("Усі завдання", tasks.findAll());
            case "3" -> showDepartment();
            case "4" -> addTask();
            case "5" -> showEmployeeTasks();
            case "6" -> deleteEmployee();
            default -> System.out.println("Невідомий пункт меню");
        }
    }

    private void printMenu() {
        System.out.println();
        System.out.println("1 - список усіх співробітників");
        System.out.println("2 - список усіх завдань");
        System.out.println("3 - співробітники зазначеного відділу");
        System.out.println("4 - додати завдання співробітнику");
        System.out.println("5 - завдання зазначеного співробітника");
        System.out.println("6 - видалити співробітника");
        System.out.println("0 - вихід");
    }

    private void showDepartment() throws SQLException {
        printDepartments(departments.findAll());
        Integer id = readInt("Номер відділу: ");
        if (id == null) {
            return;
        }
        Optional<Department> department = departments.findById(id);
        if (department.isEmpty()) {
            System.out.println("Відділ " + id + " не знайдено");
            return;
        }
        String name = department.get().name();
        printEmployees("Співробітники відділу «" + name + "»",
                employees.findByDepartment(id));
    }

    private void addTask() throws SQLException {
        Optional<Employee> found = askEmployee();
        if (found.isEmpty()) {
            return;
        }
        Employee employee = found.get();
        String text = readLine("Опис завдання (до 50 символів): ");
        if (text == null || text.isBlank()) {
            System.out.println("Опис не може бути порожнім");
            return;
        }
        if (text.length() > 50) {
            System.out.println("Опис задовгий: " + text.length()
                    + " символів");
            return;
        }
        int id = tasks.add(employee.id(), text);
        System.out.println("Додано завдання №" + id + " для "
                + employee.fullName());
        printTasks("Завдання співробітника " + employee.fullName(),
                tasks.findByEmployee(employee.id()));
    }

    private void showEmployeeTasks() throws SQLException {
        Optional<Employee> found = askEmployee();
        if (found.isPresent()) {
            Employee employee = found.get();
            printTasks("Завдання співробітника " + employee.fullName(),
                    tasks.findByEmployee(employee.id()));
        }
    }

    private void deleteEmployee() throws SQLException {
        Optional<Employee> found = askEmployee();
        if (found.isEmpty()) {
            return;
        }
        Employee employee = found.get();
        int taskCount = tasks.findByEmployee(employee.id()).size();
        if (employees.delete(employee.id())) {
            System.out.println("Видалено співробітника "
                    + employee.fullName() + " та його завдань: " + taskCount);
        }
    }

    private Optional<Employee> askEmployee() throws SQLException {
        Integer id = readInt("Номер співробітника: ");
        if (id == null) {
            return Optional.empty();
        }
        Optional<Employee> employee = employees.findById(id);
        if (employee.isEmpty()) {
            System.out.println("Співробітника " + id + " не знайдено");
        }
        return employee;
    }

    private String readLine(String prompt) {
        System.out.print(prompt);
        if (!in.hasNextLine()) {
            return null;
        }
        String line = in.nextLine().trim();
        if (echo) {
            System.out.println(line);
        }
        return line;
    }

    private Integer readInt(String prompt) {
        String line = readLine(prompt);
        if (line == null) {
            return null;
        }
        try {
            return Integer.parseInt(line);
        } catch (NumberFormatException e) {
            System.out.println("Потрібно ввести ціле число");
            return null;
        }
    }

    private static void printDepartments(List<Department> list) {
        System.out.println();
        System.out.println("Відділи:");
        System.out.printf(DEPARTMENT_ROW, "№", "Назва", "Телефон");
        for (Department d : list) {
            System.out.printf(DEPARTMENT_ROW, d.id(), d.name(),
                    orDash(d.phone()));
        }
    }

    private static void printEmployees(String title, List<Employee> list) {
        System.out.println();
        System.out.println(title + " (" + list.size() + "):");
        if (list.isEmpty()) {
            return;
        }
        System.out.printf(EMPLOYEE_ROW,
                "№", "Прізвище", "Ім'я", "Посада", "Відділ");
        for (Employee e : list) {
            System.out.printf(EMPLOYEE_ROW, e.id(), e.lastName(),
                    e.firstName(), orDash(e.position()), e.departmentName());
        }
    }

    private static void printTasks(String title, List<Task> list) {
        System.out.println();
        System.out.println(title + " (" + list.size() + "):");
        if (list.isEmpty()) {
            return;
        }
        System.out.printf(TASK_ROW, "№", "Опис завдання", "Співробітник");
        for (Task t : list) {
            System.out.printf(TASK_ROW, t.id(), t.description(),
                    t.employeeName() + " (№" + t.employeeId() + ")");
        }
    }

    private static String orDash(String value) {
        return value == null || value.isBlank() ? "-" : value;
    }
}
