/**
 * Represents a theater room with a validated positive seating capacity.
 */
public class Theater {
    private String theaterId;
    private String name;
    private int capacity;

    public Theater(String theaterId, String name, int capacity) {
        if (theaterId == null || theaterId.trim().isEmpty()) {
            throw new IllegalArgumentException("Theater ID cannot be empty.");
        }
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Theater name cannot be empty.");
        }
        if (capacity <= 0) {
            throw new IllegalArgumentException("Theater capacity must be greater than 0.");
        }
        this.theaterId = theaterId.trim();
        this.name = name.trim();
        this.capacity = capacity;
    }

    public String getTheaterId() {
        return theaterId;
    }

    public void setTheaterId(String theaterId) {
        if (theaterId == null || theaterId.trim().isEmpty()) {
            throw new IllegalArgumentException("Theater ID cannot be empty.");
        }
        this.theaterId = theaterId.trim();
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Theater name cannot be empty.");
        }
        this.name = name.trim();
    }

    public int getCapacity() {
        return capacity;
    }

    public void setCapacity(int capacity) {
        if (capacity <= 0) {
            throw new IllegalArgumentException("Theater capacity must be greater than 0.");
        }
        this.capacity = capacity;
    }

    @Override
    public String toString() {
        return String.format("[%s] %s | Capacity: %d seats", theaterId, name, capacity);
    }
}
