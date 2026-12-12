package poly.edu.controller;

import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import poly.edu.entity.Workshop;
import poly.edu.service.WorkshopService;

import java.util.Set;

@Controller
@RequestMapping("/workshops")
public class WorkshopController {

    private static final int PAGE_SIZE = 4;
    private static final Set<String> ALLOWED_SORT_FIELDS =
            Set.of("id", "title", "topic", "fee", "startDate", "capacity");

    private final WorkshopService service;

    public WorkshopController(WorkshopService service) {
        this.service = service;
    }

    @GetMapping
    public String index(@RequestParam(defaultValue = "0") int page,
                        @RequestParam(defaultValue = "id") String sort,
                        @RequestParam(defaultValue = "asc") String dir,
                        Model model) {
        String sortField = ALLOWED_SORT_FIELDS.contains(sort) ? sort : "id";
        String sortDir = "desc".equalsIgnoreCase(dir) ? "desc" : "asc";
        Sort.Direction direction = "desc".equals(sortDir) ? Sort.Direction.DESC : Sort.Direction.ASC;
        int requestedPage = Math.max(page, 0);

        Pageable pageable = PageRequest.of(requestedPage, PAGE_SIZE, Sort.by(direction, sortField));
        Page<Workshop> workshopPage = service.findAll(pageable);

        if (workshopPage.getTotalPages() > 0 && requestedPage >= workshopPage.getTotalPages()) {
            Pageable lastPageable = PageRequest.of(
                    workshopPage.getTotalPages() - 1,
                    PAGE_SIZE,
                    Sort.by(direction, sortField)
            );
            workshopPage = service.findAll(lastPageable);
        }

        model.addAttribute("workshops", workshopPage.getContent());
        model.addAttribute("sort", sortField);
        model.addAttribute("dir", sortDir);
        model.addAttribute("currentPage", workshopPage.getNumber());
        model.addAttribute("totalPages", workshopPage.getTotalPages());
        model.addAttribute("totalItems", workshopPage.getTotalElements());
        return "workshop/index";
    }

    @GetMapping("/new")
    public String createForm(Model model) {
        model.addAttribute("form", new Workshop());
        return "workshop/form";
    }

    @GetMapping("/edit/{id}")
    public String edit(@PathVariable Integer id, Model model, RedirectAttributes redirect) {
        Workshop workshop = service.findById(id).orElse(null);
        if (workshop == null) {
            redirect.addFlashAttribute("error", "Không tìm thấy workshop.");
            return "redirect:/workshops";
        }
        model.addAttribute("form", workshop);
        return "workshop/form";
    }

    @PostMapping("/save")
    public String save(@Valid @ModelAttribute("form") Workshop workshop,
                       BindingResult bindingResult,
                       RedirectAttributes redirect) {
        if (bindingResult.hasErrors()) {
            return "workshop/form";
        }
        service.save(workshop);
        redirect.addFlashAttribute("message", "Lưu workshop thành công.");
        return "redirect:/workshops";
    }

    @PostMapping("/delete/{id}")
    public String delete(@PathVariable Integer id, RedirectAttributes redirect) {
        if (service.findById(id).isEmpty()) {
            redirect.addFlashAttribute("error", "Không tìm thấy workshop.");
        } else if (service.hasRegistrations(id)) {
            redirect.addFlashAttribute("error", "Không thể xóa workshop đã có lượt đăng ký.");
        } else {
            service.delete(id);
            redirect.addFlashAttribute("message", "Xóa workshop thành công.");
        }
        return "redirect:/workshops";
    }
}
