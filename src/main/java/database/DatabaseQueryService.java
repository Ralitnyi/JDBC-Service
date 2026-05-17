package database;

import database.dto.*;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class DatabaseQueryService {
    private final Connection conn = Database.getInstance().getConnection();

    public List<MaxProjectCountClient> findMaxProjectsClient() {
        List<MaxProjectCountClient> clients = new ArrayList<>();

        try (PreparedStatement statement = conn.prepareStatement(
                Files.readString(Path.of("sql", "find_max_projects_client.sql")))) {
            ResultSet resultSet = statement.executeQuery();

            while (resultSet.next()) {
                String name = resultSet.getString("name");
                int projectCount = resultSet.getInt("project_count");
                clients.add(new MaxProjectCountClient(name, projectCount));
            }
            return clients;
        } catch (SQLException e) {
            throw new RuntimeException("Failed to execute query", e);
        } catch (IOException e) {
            throw new RuntimeException("Failed to read query", e);
        }
    }

    public List<LongestProject> findLongestProject() {
        List<LongestProject> projects = new ArrayList<>();

        try (PreparedStatement statement = conn.prepareStatement(
                Files.readString(Path.of("sql", "find_longest_project.sql")))) {
            ResultSet resultSet = statement.executeQuery();

            while (resultSet.next()) {
                String name = resultSet.getString("name");
                int monthCount = resultSet.getInt("month_count");
                projects.add(new LongestProject(name, monthCount));
            }
            return projects;
        } catch (SQLException e) {
            throw new RuntimeException("Failed to execute query", e);
        } catch (IOException e) {
            throw new RuntimeException("Failed to read query", e);
        }
    }

    public List<MaxSalary> findMaxSalary() {
        List<MaxSalary> workers = new ArrayList<>();

        try (PreparedStatement statement = conn.prepareStatement(
                Files.readString(Path.of("sql", "find_max_salary_worker.sql")))) {
            ResultSet resultSet = statement.executeQuery();

            while (resultSet.next()) {
                String name = resultSet.getString("name");
                int salary = resultSet.getInt("salary");
                workers.add(new MaxSalary(name, salary));
            }
            return workers;
        } catch (SQLException e) {
            throw new RuntimeException("Failed to execute query", e);
        } catch (IOException e) {
            throw new RuntimeException("Failed to read query", e);
        }
    }

    public List<YoungestEldestWorker> findYoungestEldestWorker() {
        List<YoungestEldestWorker> workers = new ArrayList<>();

        try (PreparedStatement statement = conn.prepareStatement(
                Files.readString(Path.of("sql", "find_youngest_eldest_workers.sql")))) {
            ResultSet resultSet = statement.executeQuery();

            while (resultSet.next()) {
                String name = resultSet.getString("name");
                String type = resultSet.getString("type");
                Date date = resultSet.getDate("birthday");
                workers.add(new YoungestEldestWorker(name, type, date));
            }
            return workers;
        } catch (SQLException e) {
            throw new RuntimeException("Failed to execute query", e);
        } catch (IOException e) {
            throw new RuntimeException("Failed to read query", e);
        }
    }

    public List<ProjectPrice> findProjectPrices() {
        List<ProjectPrice> projects = new ArrayList<>();

        try (PreparedStatement statement = conn.prepareStatement(
                Files.readString(Path.of("sql", "print_project_prices.sql")))) {
            ResultSet resultSet = statement.executeQuery();

            while (resultSet.next()) {
                String name = resultSet.getString("name");
                int price = resultSet.getInt("price");
                projects.add(new ProjectPrice(name, price));
            }
            return projects;
        } catch (SQLException e) {
            throw new RuntimeException("Failed to execute query", e);
        } catch (IOException e) {
            throw new RuntimeException("Failed to read query", e);
        }
    }

    public static void main(String[] args) {
        System.out.println(new DatabaseQueryService().findProjectPrices());
        System.out.println(new DatabaseQueryService().findMaxSalary());
        System.out.println(new DatabaseQueryService().findYoungestEldestWorker());
        System.out.println(new DatabaseQueryService().findLongestProject());
        System.out.println(new DatabaseQueryService().findMaxProjectsClient());
    }
}
