package poly.edu.controller;

import jakarta.validation.Valid;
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
import poly.edu.entity.Registration;
import poly.edu.entity.Workshop;
import poly.edu.service.RegistrationService;
import poly.edu.service.WorkshopService;

import java.time.LocalDate;

@Controller
@RequestMapping("/registrations")
public class RegistrationController {

    private final RegistrationService registrationService;
    private final WorkshopService workshopService;

    public RegistrationController(RegistrationService registrationService,
                                  WorkshopService workshopService) {
        this.registrationService = registrationService;
        this.workshopService = workshopService;
    }

    @GetMapping
    public String index(Model model) {
        model.addAttribute("registrations", registrationService.findAll());
        return "registration/index";
    }

    @GetMapping("/new")
    public String create(Model model) {
        Registration registration = new Registration();
        registration.setRegisterDate(LocalDate.now());
        populateFormModel(model, registration);
        return "registration/form";
    }

    @GetMapping("/edit/{id}")
    public String edit(@PathVariable Integer id, Model model, RedirectAttributes redirect) {
        Registration registration = registrationService.findById(id).orElse(null);
        if (registration == null) {
            redirect.addFlashAttribute("error", "Không tìm thấy lượt đăng ký.");
            return "redirect:/registrations";
        }
        populateFormModel(model, registration);
        return "registration/form";
    }

    @PostMapping("/save")
    public String save(@Valid @ModelAttribute("form") Registration registration,
                       BindingResult bindingResult,
                       @RequestParam(required = false) Integer workshopId,
                       Model model,
                       RedirectAttributes redirect) {
        Workshop workshop = (workshopId != null)
                ? workshopService.findById(workshopId).orElse(null)
                : null;
        registration.setWorkshop(workshop);

        if (workshop == null) {
            model.addAttribute("workshopError", "Vui lòng chọn workshop hợp lệ.");
        }
        if (bindingResult.hasErrors() || workshop == null) {
            model.addAttribute("workshops", workshopService.findAll());
            return "registration/form";
        }

        registrationService.save(registration);
        redirect.addFlashAttribute("message", "Lưu đăng ký thành công.");
        return "redirect:/registrations";
    }

    @PostMapping("/delete/{id}")
    public String delete(@PathVariable Integer id, RedirectAttributes redirect) {
        if (registrationService.findById(id).isEmpty()) {
            redirect.addFlashAttribute("error", "Không tìm thấy lượt đăng ký.");
        } else {
            registrationService.delete(id);
            redirect.addFlashAttribute("message", "Xóa đăng ký thành công.");
        }
        return "redirect:/registrations";
    }

    private void populateFormModel(Model model, Registration registration) {
        model.addAttribute("form", registration);
        model.addAttribute("workshops", workshopService.findAll());
    }
}
