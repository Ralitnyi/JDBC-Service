package database.dto;

import java.sql.Date;

public record YoungestEldestWorker(String name, String type, Date birthday) {
}
