package lab5.ru.fa.finance.repository;

import lab5.ru.fa.finance.model.Identifiable;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public class InMemoryRepository<T extends Identifiable<ID>, ID> implements Repository<T, ID> {
    private final Map<ID, T> entities = new HashMap<>();

    @Override
    public void save(T entity) {
        if (entity == null || entity.getId() == null) {
            throw new IllegalArgumentException("Сущность и её ID не должны быть null");
        }
        entities.put(entity.getId(), entity);
    }

    @Override
    public Optional<T> findById(ID id) {
        return Optional.ofNullable(entities.get(id));
    }

    @Override
    public List<T> findAll() {
        return new ArrayList<>(entities.values());
    }

    @Override
    public boolean deleteById(ID id) {
        return entities.remove(id) != null;
    }
}
