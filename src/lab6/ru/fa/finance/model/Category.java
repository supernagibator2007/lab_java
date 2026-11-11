package lab6.ru.fa.finance.model;

import java.util.Objects;

public class Category {
    private final String name;

    public Category(String name) {
        if (name == null || name.isBlank() || name.contains(";") || name.contains("\n") || name.contains("\r")) {
            throw new IllegalArgumentException("Некорректная категория");
        }
        this.name = name;
    }

    public String getName() { return name; }

    @Override public String toString() { return name; }
    @Override public boolean equals(Object o) {
        return o instanceof Category category && name.equals(category.name);
    }
    @Override public int hashCode() { return Objects.hash(name); }
}
