package Models;

import java.time.LocalDateTime;
import java.io.Serializable;

public class Operation implements Serializable {

    private String name;
    private final double amount;
    private final OperationType type;
    private final LocalDateTime date;

    public Operation(String name, double amount, OperationType type) {
        this.name = name;
        this.amount = amount;
        this.type = type;
        this.date = LocalDateTime.now();
    }

    public String getName() { return name; }

    public void setName(String name) { this.name = name; }

    public double getAmount() { return amount; }

    public OperationType getType() { return type; }

    public LocalDateTime getDate() { return date; }
}
