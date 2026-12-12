package poly.edu;

import org.hibernate.boot.model.naming.Identifier;
import org.hibernate.boot.model.naming.PhysicalNamingStrategyStandardImpl;
import org.hibernate.engine.jdbc.env.spi.JdbcEnvironment;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import poly.edu.entity.Registration;
import poly.edu.entity.Workshop;
import poly.edu.repository.RegistrationRepository;
import poly.edu.repository.WorkshopRepository;
import poly.edu.service.impl.RegistrationServiceImpl;
import poly.edu.service.impl.WorkshopServiceImpl;

import java.io.IOException;
import java.io.InputStream;
import java.time.LocalDate;
import java.util.Properties;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class EntityAndServiceTest {

    @Test
    void applicationPropertiesConfiguresStandardPhysicalNamingAndIsoDateFormat() throws IOException {
        Properties properties = new Properties();
        try (InputStream is = getClass().getClassLoader().getResourceAsStream("application.properties")) {
            assertNotNull(is, "application.properties must exist on classpath");
            properties.load(is);
        }

        assertEquals(
                "org.hibernate.boot.model.naming.PhysicalNamingStrategyStandardImpl",
                properties.getProperty("spring.jpa.hibernate.naming.physical-strategy")
        );
        assertEquals("iso", properties.getProperty("spring.mvc.format.date"));
    }

    @Test
    void standardPhysicalNamingPreservesSqlServerColumnNames() {
        PhysicalNamingStrategyStandardImpl strategy = new PhysicalNamingStrategyStandardImpl();
        JdbcEnvironment jdbcEnv = Mockito.mock(JdbcEnvironment.class);

        assertEquals("Workshops", strategy.toPhysicalTableName(Identifier.toIdentifier("Workshops"), jdbcEnv).getText());
        assertEquals("StartDate", strategy.toPhysicalColumnName(Identifier.toIdentifier("StartDate"), jdbcEnv).getText());
        assertEquals("StudentName", strategy.toPhysicalColumnName(Identifier.toIdentifier("StudentName"), jdbcEnv).getText());
        assertEquals("RegisterDate", strategy.toPhysicalColumnName(Identifier.toIdentifier("RegisterDate"), jdbcEnv).getText());
        assertEquals("WorkshopId", strategy.toPhysicalColumnName(Identifier.toIdentifier("WorkshopId"), jdbcEnv).getText());
    }

    @Test
    void workshopServiceDefaultsNullActiveFlagAndSaves() {
        WorkshopRepository workshopRepo = mock(WorkshopRepository.class);
        RegistrationRepository regRepo = mock(RegistrationRepository.class);
        WorkshopServiceImpl service = new WorkshopServiceImpl(workshopRepo, regRepo);

        when(workshopRepo.save(any(Workshop.class))).thenAnswer(inv -> inv.getArgument(0));

        Workshop newWorkshop = new Workshop();
        newWorkshop.setActive(null);
        Workshop savedNew = service.save(newWorkshop);
        assertTrue(savedNew.getActive());

        Workshop existingWorkshop = new Workshop();
        existingWorkshop.setId(5);
        existingWorkshop.setActive(null);
        Workshop savedExisting = service.save(existingWorkshop);
        assertFalse(savedExisting.getActive());
    }

    @Test
    void registrationServiceDefaultsDateAndPaidFlag() {
        RegistrationRepository regRepo = mock(RegistrationRepository.class);
        RegistrationServiceImpl service = new RegistrationServiceImpl(regRepo);

        when(regRepo.save(any(Registration.class))).thenAnswer(inv -> inv.getArgument(0));

        Registration reg = new Registration();
        reg.setRegisterDate(null);
        reg.setPaid(null);
        Registration saved = service.save(reg);

        assertEquals(LocalDate.now(), saved.getRegisterDate());
        assertFalse(saved.getPaid());
    }

    @Test
    void entityLifecycleCallbacksTrimStringsAndNormalizeBlankPhone() {
        Workshop workshop = new Workshop();
        workshop.setTitle("  Spring Boot  ");
        workshop.setTopic("  Backend  ");
        workshop.setActive(null);
        workshop.normalizeFields();

        assertEquals("Spring Boot", workshop.getTitle());
        assertEquals("Backend", workshop.getTopic());
        assertTrue(workshop.getActive());

        Registration reg = new Registration();
        reg.setStudentName("  Nguyen Van An  ");
        reg.setEmail("  an@gmail.com  ");
        reg.setPhone("   ");
        reg.beforeInsert();

        assertEquals("Nguyen Van An", reg.getStudentName());
        assertEquals("an@gmail.com", reg.getEmail());
        assertNull(reg.getPhone());
        assertNotNull(reg.getRegisterDate());
        assertFalse(reg.getPaid());
    }
}
