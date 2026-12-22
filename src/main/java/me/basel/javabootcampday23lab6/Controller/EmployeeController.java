package me.basel.javabootcampday23lab6.Controller;

import jakarta.validation.Valid;
import me.basel.javabootcampday23lab6.Api.ApiResponse;
import me.basel.javabootcampday23lab6.Model.Employee;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.Errors;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/employee")
public class EmployeeController {

    // id -> employee, for easier access than arraylist
    private final Map<String, Employee> employees = new HashMap<>();

    @GetMapping("/get")
    public ResponseEntity<?> getAllEmployees() {
        return ResponseEntity.status(200).body(employees.values());
    }

    @PostMapping("/add")
    public ResponseEntity<?> addEmployee(@RequestBody @Valid Employee employee, Errors errors) {
        if (errors.hasErrors()) {
            String message = errors.getFieldError().getDefaultMessage();
            return ResponseEntity.status(400).body(message);
        }

        if (employees.containsKey(employee.getId())) {
            return ResponseEntity.status(400).body(new ApiResponse("Employee with that id already exists"));
        }

        if (employee.isOnLeave()) {
            return ResponseEntity.status(400).body(new ApiResponse("Employee on leave must be initialized as false"));
        }

        employees.put(employee.getId(), employee);
        return ResponseEntity.status(200).body(new ApiResponse("Employee added successfully"));
    }

    @PutMapping("/update/{id}")
    public ResponseEntity<?> updateEmployee(@PathVariable String id, @RequestBody @Valid Employee employee, Errors errors) {
        if (errors.hasErrors()) {
            String message = errors.getFieldError().getDefaultMessage();
            return ResponseEntity.status(400).body(message);
        }

        if (!employees.containsKey(id)) {
            return ResponseEntity.status(400).body(new ApiResponse("Employee not found with that id"));
        }

        employees.put(id, employee);    // this will replace the old employee, since both shares the same id
        return ResponseEntity.status(200).body(new ApiResponse("Employee updated successfully"));
    }

    @DeleteMapping("/delete/{id}")
    public ResponseEntity<?> deleteEmployee(@PathVariable String id) {
        if (!employees.containsKey(id)) {
            return ResponseEntity.status(400).body(new ApiResponse("Employee not found with that id"));
        }

        employees.remove(id);
        return ResponseEntity.status(200).body("Employee deleted successfully");
    }

    @GetMapping("/get-employees-by-position/{position}")
    public ResponseEntity<?> getEmployeesByPosition(@PathVariable String position) {
        if (!position.equals("supervisor") && !position.equals("coordinator")) {
            return ResponseEntity.status(400).body(new ApiResponse("Position must be either supervisor or coordinator"));
        }

        List<Employee> employeesByPosition = new ArrayList<>();
        for (Employee employee : employees.values()) {
            if (employee.getPosition().equals(position)) {
                employeesByPosition.add(employee);
            }
        }
        return ResponseEntity.status(200).body(employeesByPosition);
    }

    @GetMapping("/get-employees-by-age-range/{min}/{max}")
    public ResponseEntity<?> getEmployeesByAgeRange(@PathVariable int min, @PathVariable int max) {
        if (min <= 25) {
            return ResponseEntity.status(400).body(new ApiResponse("Min age must be above 25"));
        }

        if (min > max) {
            return ResponseEntity.status(400).body(new ApiResponse("Min must be smaller than or equal to max"));
        }

        List<Employee> employeesByAgeRange = new ArrayList<>();
        for (Employee employee : employees.values()) {
            if (employee.getAge() >= min && employee.getAge() <= max) {
                employeesByAgeRange.add(employee);
            }
        }
        return ResponseEntity.status(200).body(employeesByAgeRange);
    }

    @PutMapping("/apply-for-annual-leave/{id}")
    public ResponseEntity<?> applyForAnnualLeave(@PathVariable String id) {
        Employee employee = employees.get(id);
        if (employee == null) {
            return ResponseEntity.status(400).body(new ApiResponse("Employee with that id not found"));
        }

        if (employee.isOnLeave()) {
            return ResponseEntity.status(400).body(new ApiResponse("Employee is already on leave"));
        }

        if (employee.getAnnualLeave() <= 0) {
            return ResponseEntity.status(400).body(new ApiResponse("Employee annual leave is zero"));
        }

        employee.setOnLeave(true);
        employee.setAnnualLeave(employee.getAnnualLeave() - 1);
        return ResponseEntity.status(200).body(new ApiResponse("Employee set to annual leave successfully"));
    }

    @GetMapping("/get-employees-with-no-annual-leave")
    public ResponseEntity<?> getEmployeesWithNoAnnualLeave() {
        List<Employee> employeesWithNoAnnualLeave = new ArrayList<>();
        for (Employee employee : employees.values()) {
            if (employee.getAnnualLeave() <= 0) {
                employeesWithNoAnnualLeave.add(employee);
            }
        }
        return ResponseEntity.status(200).body(employeesWithNoAnnualLeave);
    }

    @PutMapping("/promote-employee/{requesterId}/{employeeId}")
    public ResponseEntity<?> promoteEmployee(@PathVariable String requesterId, @PathVariable String employeeId) {
        Employee requester = employees.get(requesterId);
        if (requester == null) {
            return ResponseEntity.status(400).body(new ApiResponse("Requester with that id not found"));
        }

        if (!requester.getPosition().equals("supervisor")) {
            return ResponseEntity.status(400).body(new ApiResponse("Requester is not a supervisor"));
        }

        Employee employee = employees.get(employeeId);
        if (employee == null) {
            return ResponseEntity.status(400).body(new ApiResponse("Employee with that id not found"));
        }

        if (employee.getAge() < 30) {
            return ResponseEntity.status(400).body(new ApiResponse("Employee age is less than 30"));
        }

        if (employee.isOnLeave()) {
            return ResponseEntity.status(400).body(new ApiResponse("Employee is on leave"));
        }

        if (employee.getPosition().equals("supervisor")) {
            return ResponseEntity.status(400).body(new ApiResponse("Employee is already supervisor"));
        }

        employee.setPosition("supervisor");
        return ResponseEntity.status(200).body(new ApiResponse("Employee set to supervisor successfully"));
    }
}
