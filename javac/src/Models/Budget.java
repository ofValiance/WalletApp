package Models;

import java.io.Serializable;

public class Budget implements Serializable {

    private String name;
    private double limit;
    private double excess;
    private boolean isExceeded;

    public Budget(String name) {
        this.name = name;
        this.limit = 0.0f;
        this.excess = 0.0f;
        this.isExceeded = false;
    }

    public String getName() { return name; }

    public void setName(String name) { this.name = name; }

    public double getLimit() { return limit; }

    public void setLimit(double limit) { this.limit = limit; }

    public double getExcess() { return excess; }

    public void setExcess(double excess) { this.excess = excess; }

    public boolean isExceeded() { return isExceeded; }

    public void setIsExceeded(boolean exceeded) { isExceeded = exceeded; }
}
