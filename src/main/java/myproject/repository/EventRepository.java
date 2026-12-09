package myproject.repository;

import myproject.model.event.SportEvent;
import java.util.List;
import java.util.Optional;

public interface EventRepository {
    void save(SportEvent event);
    Optional<SportEvent> findById(String id);
    List<SportEvent> findAll();
}
