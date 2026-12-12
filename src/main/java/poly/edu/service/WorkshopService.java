package poly.edu.service;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import poly.edu.entity.Workshop;
import java.util.List;
import java.util.Optional;

public interface WorkshopService {
    List<Workshop> findAll();
    Optional<Workshop> findById(Integer id);
    Workshop save(Workshop workshop);
    void delete(Integer id);
    Page<Workshop> findAll(Pageable pageable);
    boolean hasRegistrations(Integer id);
}
