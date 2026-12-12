package poly.edu.service;

import poly.edu.entity.Registration;
import java.util.List;
import java.util.Optional;

public interface RegistrationService {
    List<Registration> findAll();
    Optional<Registration> findById(Integer id);
    Registration save(Registration registration);
    void delete(Integer id);
}
