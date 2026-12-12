package poly.edu;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.web.servlet.MockMvc;
import poly.edu.controller.RegistrationController;
import poly.edu.entity.Registration;
import poly.edu.entity.Workshop;
import poly.edu.service.RegistrationService;
import poly.edu.service.WorkshopService;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.hamcrest.Matchers.containsString;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.flash;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

@WebMvcTest(RegistrationController.class)
class RegistrationControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private RegistrationService registrationService;

    @MockBean
    private WorkshopService workshopService;

    private Workshop sampleWorkshop() {
        Workshop workshop = new Workshop();
        workshop.setId(1);
        workshop.setTitle("Spring Boot MVC");
        workshop.setTopic("Backend");
        workshop.setFee(50000.0);
        workshop.setStartDate(LocalDate.of(2026, 6, 10));
        workshop.setCapacity(40);
        workshop.setActive(true);
        return workshop;
    }

    private Registration sampleRegistration(Workshop workshop) {
        Registration registration = new Registration();
        registration.setId(10);
        registration.setStudentName("Nguyen Van An");
        registration.setEmail("an@gmail.com");
        registration.setPhone("0901111111");
        registration.setRegisterDate(LocalDate.of(2026, 6, 1));
        registration.setPaid(true);
        registration.setWorkshop(workshop);
        return registration;
    }

    @Test
    void indexRendersRegistrations() throws Exception {
        Workshop workshop = sampleWorkshop();
        Registration registration = sampleRegistration(workshop);
        when(registrationService.findAll()).thenReturn(List.of(registration));

        mockMvc.perform(get("/registrations"))
                .andExpect(status().isOk())
                .andExpect(view().name("registration/index"))
                .andExpect(content().string(containsString("Nguyen Van An")))
                .andExpect(content().string(containsString("Spring Boot MVC")));
    }

    @Test
    void indexHandlesNullPaidAndNullWorkshopSafely() throws Exception {
        Registration registration = sampleRegistration(null);
        registration.setPaid(null);
        when(registrationService.findAll()).thenReturn(List.of(registration));

        mockMvc.perform(get("/registrations"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Chưa thanh toán")));
    }

    @Test
    void editRendersIsoDateAndSelectedWorkshop() throws Exception {
        Workshop workshop = sampleWorkshop();
        Registration registration = sampleRegistration(workshop);
        when(registrationService.findById(10)).thenReturn(Optional.of(registration));
        when(workshopService.findAll()).thenReturn(List.of(workshop));

        mockMvc.perform(get("/registrations/edit/10"))
                .andExpect(status().isOk())
                .andExpect(view().name("registration/form"))
                .andExpect(content().string(containsString("value=\"2026-06-01\"")))
                .andExpect(content().string(containsString("selected=\"selected\"")));
    }

    @Test
    void saveWithoutWorkshopIdShowsFormErrorInsteadOf400() throws Exception {
        when(workshopService.findAll()).thenReturn(List.of(sampleWorkshop()));

        mockMvc.perform(post("/registrations/save")
                        .param("studentName", "Nguyen Van An")
                        .param("email", "an@gmail.com")
                        .param("registerDate", "2026-06-01"))
                .andExpect(status().isOk())
                .andExpect(view().name("registration/form"))
                .andExpect(model().attributeExists("workshopError"));

        verify(registrationService, never()).save(any(Registration.class));
    }

    @Test
    void saveInvalidEmailReturnsFormWithErrors() throws Exception {
        Workshop workshop = sampleWorkshop();
        when(workshopService.findById(1)).thenReturn(Optional.of(workshop));
        when(workshopService.findAll()).thenReturn(List.of(workshop));

        mockMvc.perform(post("/registrations/save")
                        .param("studentName", "Nguyen Van An")
                        .param("email", "not-an-email")
                        .param("registerDate", "2026-06-01")
                        .param("workshopId", "1"))
                .andExpect(status().isOk())
                .andExpect(view().name("registration/form"))
                .andExpect(model().attributeHasFieldErrors("form", "email"));

        verify(registrationService, never()).save(any(Registration.class));
    }

    @Test
    void saveValidRegistrationRedirectsWithMessage() throws Exception {
        Workshop workshop = sampleWorkshop();
        when(workshopService.findById(1)).thenReturn(Optional.of(workshop));
        when(registrationService.save(any(Registration.class))).thenAnswer(inv -> inv.getArgument(0));

        mockMvc.perform(post("/registrations/save")
                        .param("studentName", "Nguyen Van An")
                        .param("email", "an@gmail.com")
                        .param("phone", "0901111111")
                        .param("registerDate", "2026-06-01")
                        .param("workshopId", "1")
                        .param("paid", "true"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/registrations"))
                .andExpect(flash().attributeExists("message"));

        verify(registrationService).save(any(Registration.class));
    }

    @Test
    void deleteMissingRegistrationRedirectsWithError() throws Exception {
        when(registrationService.findById(99)).thenReturn(Optional.empty());

        mockMvc.perform(post("/registrations/delete/99"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/registrations"))
                .andExpect(flash().attributeExists("error"));

        verify(registrationService, never()).delete(99);
    }

    @Test
    void deleteExistingRegistrationRedirectsWithMessage() throws Exception {
        Workshop workshop = sampleWorkshop();
        when(registrationService.findById(10)).thenReturn(Optional.of(sampleRegistration(workshop)));

        mockMvc.perform(post("/registrations/delete/10"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/registrations"))
                .andExpect(flash().attributeExists("message"));

        verify(registrationService).delete(10);
    }
}
