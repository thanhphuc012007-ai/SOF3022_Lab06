package poly.edu.repository;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import poly.edu.entity.Registration;

import java.util.List;
import java.util.Optional;

public interface RegistrationRepository extends JpaRepository<Registration, Integer> {

    boolean existsByWorkshop_Id(Integer workshopId);

    @Override
    @EntityGraph(attributePaths = "workshop")
    List<Registration> findAll();

    @Override
    @EntityGraph(attributePaths = "workshop")
    Optional<Registration> findById(Integer id);
}
