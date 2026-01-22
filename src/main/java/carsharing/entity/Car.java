package carsharing.entity;

import java.util.Objects;

public class Car implements Nameable {
    private int id;
    private String name;
    private int companyId;

    public Car(int id, String name, int companyId) {
        this.id = id;
        this.name = name;
        this.companyId = companyId;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public int getCompanyId() {
        return companyId;
    }

    public void setCompanyId(int companyId) {
        this.companyId = companyId;
    }

    @Override
    public boolean equals(Object o) {
        if (!(o instanceof Car car)) return false;
        return id == car.id &&
                Objects.equals(name, car.name) &&
                companyId == car.companyId;
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, name, companyId);
    }

    @Override
    public String toString() {
        return id + ". " + name;
    }
}
