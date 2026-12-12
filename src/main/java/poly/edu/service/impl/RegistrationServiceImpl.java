package poly.edu.service.impl;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import poly.edu.entity.Registration;
import poly.edu.repository.RegistrationRepository;
import poly.edu.service.RegistrationService;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Service
@Transactional(readOnly = true)
public class RegistrationServiceImpl implements RegistrationService {

    private final RegistrationRepository repository;

    public RegistrationServiceImpl(RegistrationRepository repository) {
        this.repository = repository;
    }

    @Override
    public List<Registration> findAll() {
        return repository.findAll();
    }

    @Override
    public Optional<Registration> findById(Integer id) {
        return repository.findById(id);
    }

    @Override
    @Transactional
    public Registration save(Registration registration) {
        if (registration.getRegisterDate() == null) {
            registration.setRegisterDate(LocalDate.now());
        }
        if (registration.getPaid() == null) {
            registration.setPaid(false);
        }
        return repository.save(registration);
    }

    @Override
    @Transactional
    public void delete(Integer id) {
        repository.deleteById(id);
    }
}
