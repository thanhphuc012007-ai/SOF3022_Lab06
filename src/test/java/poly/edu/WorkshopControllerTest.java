package poly.edu;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.test.web.servlet.MockMvc;
import poly.edu.controller.HomeController;
import poly.edu.controller.WorkshopController;
import poly.edu.entity.Workshop;
import poly.edu.service.WorkshopService;

import java.nio.charset.StandardCharsets;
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

@WebMvcTest({WorkshopController.class, HomeController.class})
class WorkshopControllerTest {

    @Autowired
    private MockMvc mockMvc;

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

    @Test
    void rootRedirectsToWorkshops() throws Exception {
        mockMvc.perform(get("/"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/workshops"));
    }

    @Test
    void indexRendersPagedWorkshopsAndSanitizesSortParams() throws Exception {
        Workshop workshop = sampleWorkshop();
        Page<Workshop> page = new PageImpl<>(
                List.of(workshop),
                PageRequest.of(0, 4, Sort.by(Sort.Direction.ASC, "id")),
                1
        );
        when(workshopService.findAll(any(Pageable.class))).thenReturn(page);

        mockMvc.perform(get("/workshops")
                        .param("page", "-2")
                        .param("sort", "unknownField")
                        .param("dir", "invalidDir"))
                .andExpect(status().isOk())
                .andExpect(view().name("workshop/index"))
                .andExpect(model().attribute("sort", "id"))
                .andExpect(model().attribute("dir", "asc"))
                .andExpect(model().attribute("currentPage", 0))
                .andExpect(content().string(containsString("Spring Boot MVC")))
                .andExpect(content().string(containsString("50,000 đ")));
    }

    @Test
    void indexHandlesNullFeeAndNullActiveSafely() throws Exception {
        Workshop workshop = sampleWorkshop();
        workshop.setFee(null);
        workshop.setActive(null);
        Page<Workshop> page = new PageImpl<>(
                List.of(workshop),
                PageRequest.of(0, 4, Sort.by(Sort.Direction.ASC, "id")),
                1
        );
        when(workshopService.findAll(any(Pageable.class))).thenReturn(page);

        mockMvc.perform(get("/workshops"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("0 đ")))
                .andExpect(content().string(containsString("Đã đóng")));
    }

    @Test
    void indexClampsOutOfRangePageToLastPage() throws Exception {
        Workshop workshop = sampleWorkshop();
        Page<Workshop> emptyHighPage = new PageImpl<>(
                List.of(),
                PageRequest.of(9, 4, Sort.by(Sort.Direction.ASC, "id")),
                8
        );
        Page<Workshop> lastPage = new PageImpl<>(
                List.of(workshop),
                PageRequest.of(1, 4, Sort.by(Sort.Direction.ASC, "id")),
                8
        );
        when(workshopService.findAll(PageRequest.of(9, 4, Sort.by(Sort.Direction.ASC, "id"))))
                .thenReturn(emptyHighPage);
        when(workshopService.findAll(PageRequest.of(1, 4, Sort.by(Sort.Direction.ASC, "id"))))
                .thenReturn(lastPage);

        mockMvc.perform(get("/workshops").param("page", "9"))
                .andExpect(status().isOk())
                .andExpect(model().attribute("currentPage", 1))
                .andExpect(content().string(containsString("Spring Boot MVC")));
    }

    @Test
    void editRendersIsoDateForHtmlDateInput() throws Exception {
        Workshop workshop = sampleWorkshop();
        when(workshopService.findById(1)).thenReturn(Optional.of(workshop));

        String html = mockMvc.perform(get("/workshops/edit/1"))
                .andExpect(status().isOk())
                .andExpect(view().name("workshop/form"))
                .andExpect(content().string(containsString("value=\"2026-06-10\"")))
                .andReturn()
                .getResponse()
                .getContentAsString(StandardCharsets.UTF_8);

        org.junit.jupiter.api.Assertions.assertTrue(html.contains("CẬP NHẬT WORKSHOP"));
        verify(workshopService, never()).findAll();
    }

    @Test
    void editMissingWorkshopRedirectsWithError() throws Exception {
        when(workshopService.findById(99)).thenReturn(Optional.empty());

        mockMvc.perform(get("/workshops/edit/99"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/workshops"))
                .andExpect(flash().attributeExists("error"));
    }

    @Test
    void saveValidWorkshopRedirectsWithMessage() throws Exception {
        when(workshopService.save(any(Workshop.class))).thenAnswer(inv -> inv.getArgument(0));

        mockMvc.perform(post("/workshops/save")
                        .param("title", "Docker Basics")
                        .param("topic", "DevOps")
                        .param("fee", "100000")
                        .param("startDate", "2026-07-01")
                        .param("capacity", "30")
                        .param("active", "true"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/workshops"))
                .andExpect(flash().attributeExists("message"));

        verify(workshopService).save(any(Workshop.class));
    }

    @Test
    void saveInvalidWorkshopReturnsFormWithValidationErrors() throws Exception {
        mockMvc.perform(post("/workshops/save")
                        .param("title", "   ")
                        .param("topic", "DevOps")
                        .param("fee", "-10")
                        .param("startDate", "2026-07-01")
                        .param("capacity", "0"))
                .andExpect(status().isOk())
                .andExpect(view().name("workshop/form"))
                .andExpect(model().attributeHasFieldErrors("form", "title", "fee", "capacity"));

        verify(workshopService, never()).save(any(Workshop.class));
    }

    @Test
    void deleteBlocksWhenRegistrationsExist() throws Exception {
        when(workshopService.findById(1)).thenReturn(Optional.of(sampleWorkshop()));
        when(workshopService.hasRegistrations(1)).thenReturn(true);

        mockMvc.perform(post("/workshops/delete/1"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/workshops"))
                .andExpect(flash().attributeExists("error"));

        verify(workshopService, never()).delete(1);
    }

    @Test
    void deleteRemovesUnusedWorkshop() throws Exception {
        when(workshopService.findById(1)).thenReturn(Optional.of(sampleWorkshop()));
        when(workshopService.hasRegistrations(1)).thenReturn(false);

        mockMvc.perform(post("/workshops/delete/1"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/workshops"))
                .andExpect(flash().attributeExists("message"));

        verify(workshopService).delete(1);
    }

    @Test
    void deleteMissingWorkshopShowsError() throws Exception {
        when(workshopService.findById(99)).thenReturn(Optional.empty());

        mockMvc.perform(post("/workshops/delete/99"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/workshops"))
                .andExpect(flash().attributeExists("error"));

        verify(workshopService, never()).delete(99);
    }
}
