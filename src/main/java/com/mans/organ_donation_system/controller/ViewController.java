package com.mans.organ_donation_system.controller;

import com.mans.organ_donation_system.model.Donor;
import com.mans.organ_donation_system.model.Organ;
import com.mans.organ_donation_system.model.Recipient;
import com.mans.organ_donation_system.model.Transplant;
import com.mans.organ_donation_system.model.enums.OrganStatus;
import com.mans.organ_donation_system.model.enums.TransplantOutcome;
import com.mans.organ_donation_system.service.AuditLogService;
import com.mans.organ_donation_system.service.DonorService;
import com.mans.organ_donation_system.service.OrganService;
import com.mans.organ_donation_system.service.RecipientService;
import com.mans.organ_donation_system.service.TransplantService;
import com.mans.organ_donation_system.util.SecurityUtils;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/**
 * Контроллер для отображения HTML страниц (Thymeleaf)
 * Отличается от RestController - возвращает HTML вместо JSON
 * 
 * Рефакторинг: использует только Services, не Repositories напрямую
 * (соблюдение слоистой архитектуры Controller -> Service -> Repository)
 */
@Controller
public class ViewController {

    private final TransplantService transplantService;
    private final DonorService donorService;
    private final OrganService organService;
    private final RecipientService recipientService;
    private final AuditLogService auditLogService;

    public ViewController(TransplantService transplantService,
                         DonorService donorService,
                         OrganService organService,
                         RecipientService recipientService,
                         AuditLogService auditLogService) {
        this.transplantService = transplantService;
        this.donorService = donorService;
        this.organService = organService;
        this.recipientService = recipientService;
        this.auditLogService = auditLogService;
    }

    /**
     * Главная страница (Dashboard) со статистикой
     * URL: GET http://localhost:8080/
     */
    @GetMapping("/")
    public String dashboard(Model model) {
        // Передаем статистику на главную страницу (используем Services вместо Repositories)
        model.addAttribute("donorsCount", donorService.countAllDonors());
        model.addAttribute("organsAvailable", organService.countByStatus(OrganStatus.AVAILABLE));
        model.addAttribute("organsReserved", organService.countByStatus(OrganStatus.RESERVED));
        model.addAttribute("recipientsCount", recipientService.countAllRecipients());
        model.addAttribute("transplantsCount", transplantService.getAllTransplants().size());
        model.addAttribute("transplantsPending", transplantService.getAllTransplants().stream()
                .filter(t -> t.getOutcome() == TransplantOutcome.PENDING)
                .count());
        
        return "index"; // Ищет файл templates/index.html
    }

    /**
     * Страница управления органами
     * URL: GET http://localhost:8080/organs
     */
    @GetMapping("/organs")
    public String listOrgans(Model model) {
        model.addAttribute("organs", organService.getAllOrgans());
        model.addAttribute("availableOrgans", organService.getOrgansByStatus(OrganStatus.AVAILABLE));
        model.addAttribute("reservedOrgans", organService.getOrgansByStatus(OrganStatus.RESERVED));
        return "organs"; // Ищет файл templates/organs.html
    }

    /**
     * Алиас для обратной совместимости
     */
    @GetMapping("/organs-view")
    public String organsPage(Model model) {
        return listOrgans(model);
    }

    /**
     * Страница входа в систему
     * URL: GET http://localhost:8080/login
     */
    @GetMapping("/login")
    public String loginPage() {
        return "login"; // Ищет файл templates/login.html
    }

    /**
     * Метод для кнопки "MATCH" на фронтенде
     * Выполняет автоматический подбор реципиента для органа
     * URL: POST http://localhost:8080/perform-match
     */
    @PostMapping("/perform-match")
    public String performMatch(@RequestParam Long organId, RedirectAttributes redirectAttributes) {
        try {
            transplantService.createAutoMatch(organId); // Используем алгоритм матчинга
            redirectAttributes.addFlashAttribute("successMessage", 
                    "Орган успешно подобран реципиенту!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", 
                    "Ошибка при подборе: " + e.getMessage());
        }
        return "redirect:/organs";
    }

    // ========== CRUD ОПЕРАЦИИ ДЛЯ ДОНОРОВ ==========

    /**
     * Страница списка всех доноров
     * URL: GET http://localhost:8080/donors
     */
    @GetMapping("/donors")
    public String listDonors(Model model) {
        model.addAttribute("donors", donorService.getAllDonors());
        return "donors";
    }

    /**
     * Алиас для обратной совместимости
     */
    @GetMapping("/donors-view")
    public String listDonorsView(Model model) {
        return listDonors(model);
    }

    /**
     * Форма добавления нового донора
     * URL: GET http://localhost:8080/donor/add
     */
    @GetMapping("/donor/add")
    public String showDonorForm(Model model) {
        model.addAttribute("donor", new Donor());
        model.addAttribute("isEdit", false);
        return "donor-form";
    }

    /**
     * Форма редактирования существующего донора
     * URL: GET http://localhost:8080/donor/edit/{id}
     */
    @GetMapping("/donor/edit/{id}")
    public String editDonor(@PathVariable Long id, Model model) {
        Donor donor = donorService.getDonorById(id);
        model.addAttribute("donor", donor);
        model.addAttribute("isEdit", true);
        return "donor-form";
    }

    /**
     * Сохранение донора (создание или обновление)
     * URL: POST http://localhost:8080/donor/save
     */
    @PostMapping("/donor/save")
    public String saveDonor(@Valid @ModelAttribute Donor donor, 
                           BindingResult bindingResult,
                           RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            redirectAttributes.addFlashAttribute("errorMessage", 
                    "Ошибка валидации данных. Проверьте введенные значения.");
            return donor.getId() != null ? "redirect:/donor/edit/" + donor.getId() 
                                         : "redirect:/donor/add";
        }

        try {
            boolean isNew = donor.getId() == null;
            Donor savedDonor = donorService.registerDonor(donor);
            
            String username = SecurityUtils.getCurrentUsername();
            if (isNew) {
                auditLogService.logDonorCreated(
                    savedDonor.getId(), 
                    savedDonor.getFirstName() + " " + savedDonor.getLastName(), 
                    username
                );
                redirectAttributes.addFlashAttribute("successMessage", 
                        "Донор успешно добавлен!");
            } else {
                auditLogService.logAction("UPDATE_DONOR", 
                    String.format("Обновлен донор ID: %d, Имя: %s %s", 
                        savedDonor.getId(), savedDonor.getFirstName(), savedDonor.getLastName()),
                    username);
                redirectAttributes.addFlashAttribute("successMessage", 
                        "Донор успешно обновлен!");
            }
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", 
                    "Ошибка при сохранении: " + e.getMessage());
        }
        
        return "redirect:/donors";
    }

    /**
     * Удаление донора
     * URL: POST http://localhost:8080/donor/delete/{id}
     */
    @PostMapping("/donor/delete/{id}")
    public String deleteDonor(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            Donor donor = donorService.getDonorById(id);
            String donorName = donor.getFirstName() + " " + donor.getLastName();
            
            donorService.deleteDonor(id);
            
            String username = SecurityUtils.getCurrentUsername();
            auditLogService.logDonorDeleted(id, username);
            
            redirectAttributes.addFlashAttribute("successMessage", 
                    "Донор " + donorName + " успешно удален!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", 
                    "Ошибка при удалении: " + e.getMessage());
        }
        
        return "redirect:/donors";
    }

    // ========== CRUD ОПЕРАЦИИ ДЛЯ РЕЦИПИЕНТОВ ==========

    /**
     * Страница списка всех реципиентов
     * URL: GET http://localhost:8080/recipients
     */
    @GetMapping("/recipients")
    public String listRecipients(Model model) {
        model.addAttribute("recipients", recipientService.getAllRecipients());
        return "recipients";
    }

    /**
     * Алиас для обратной совместимости
     */
    @GetMapping("/recipients-view")
    public String listRecipientsView(Model model) {
        return listRecipients(model);
    }

    /**
     * Форма добавления нового реципиента
     * URL: GET http://localhost:8080/recipient/add
     */
    @GetMapping("/recipient/add")
    public String showRecipientForm(Model model) {
        model.addAttribute("recipient", new Recipient());
        model.addAttribute("isEdit", false);
        return "recipient-form";
    }

    /**
     * Форма редактирования существующего реципиента
     * URL: GET http://localhost:8080/recipient/edit/{id}
     */
    @GetMapping("/recipient/edit/{id}")
    public String editRecipient(@PathVariable Long id, Model model) {
        Recipient recipient = recipientService.getRecipientById(id);
        model.addAttribute("recipient", recipient);
        model.addAttribute("isEdit", true);
        return "recipient-form";
    }

    /**
     * Сохранение реципиента (создание или обновление)
     * URL: POST http://localhost:8080/recipient/save
     */
    @PostMapping("/recipient/save")
    public String saveRecipient(@Valid @ModelAttribute Recipient recipient, 
                               BindingResult bindingResult,
                               RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            redirectAttributes.addFlashAttribute("errorMessage", 
                    "Ошибка валидации данных. Проверьте введенные значения.");
            return recipient.getId() != null ? "redirect:/recipient/edit/" + recipient.getId() 
                                             : "redirect:/recipient/add";
        }

        try {
            boolean isNew = recipient.getId() == null;
            Recipient savedRecipient = recipientService.addRecipient(recipient);
            
            String username = SecurityUtils.getCurrentUsername();
            if (isNew) {
                auditLogService.logRecipientRegistered(
                    savedRecipient.getId(), 
                    savedRecipient.getFullName(), 
                    savedRecipient.getNeededOrgan().getName(),
                    username
                );
                redirectAttributes.addFlashAttribute("successMessage", 
                        "Реципиент успешно добавлен!");
            } else {
                auditLogService.logAction("UPDATE_RECIPIENT", 
                    String.format("Обновлен реципиент ID: %d, Имя: %s, Нужен орган: %s", 
                        savedRecipient.getId(), savedRecipient.getFullName(), savedRecipient.getNeededOrgan()),
                    username);
                redirectAttributes.addFlashAttribute("successMessage", 
                        "Реципиент успешно обновлен!");
            }
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", 
                    "Ошибка при сохранении: " + e.getMessage());
        }
        
        return "redirect:/recipients";
    }

    /**
     * Удаление реципиента
     * URL: POST http://localhost:8080/recipient/delete/{id}
     */
    @PostMapping("/recipient/delete/{id}")
    public String deleteRecipient(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            Recipient recipient = recipientService.getRecipientById(id);
            String recipientName = recipient.getFullName();
            
            recipientService.removeRecipient(id);
            
            String username = SecurityUtils.getCurrentUsername();
            auditLogService.logAction("DELETE_RECIPIENT", 
                String.format("Удален реципиент ID: %d, Имя: %s", id, recipientName),
                username);
            
            redirectAttributes.addFlashAttribute("successMessage", 
                    "Реципиент " + recipientName + " успешно удален!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", 
                    "Ошибка при удалении: " + e.getMessage());
        }
        
        return "redirect:/recipients";
    }

    // ========== CRUD ОПЕРАЦИИ ДЛЯ ТРАНСПЛАНТАЦИЙ ==========

    /**
     * Страница списка всех трансплантаций
     * URL: GET http://localhost:8080/transplants
     */
    @GetMapping("/transplants")
    public String listTransplants(Model model) {
        model.addAttribute("transplants", transplantService.getAllTransplants());
        return "transplants";
    }

    /**
     * Алиас для обратной совместимости
     */
    @GetMapping("/transplants-view")
    public String listTransplantsView(Model model) {
        return listTransplants(model);
    }

    /**
     * Форма редактирования трансплантации (изменение outcome)
     * URL: GET http://localhost:8080/transplant/edit/{id}
     */
    @GetMapping("/transplant/edit/{id}")
    public String editTransplant(@PathVariable Long id, Model model) {
        Transplant transplant = transplantService.getTransplantById(id);
        model.addAttribute("transplant", transplant);
        return "transplant-form";
    }

    /**
     * Сохранение изменений трансплантации (только outcome)
     * URL: POST http://localhost:8080/transplant/save
     */
    @PostMapping("/transplant/save")
    public String saveTransplant(@ModelAttribute Transplant transplant,
                                RedirectAttributes redirectAttributes) {
        try {
            Transplant savedTransplant = transplantService.updateTransplant(transplant);
            
            String username = SecurityUtils.getCurrentUsername();
            auditLogService.logAction("UPDATE_TRANSPLANT", 
                String.format("Обновлен исход трансплантации ID: %d, Исход: %s", 
                    savedTransplant.getId(), savedTransplant.getOutcome()),
                username);
            
            redirectAttributes.addFlashAttribute("successMessage", 
                    "Исход трансплантации успешно обновлен!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", 
                    "Ошибка при сохранении: " + e.getMessage());
        }
        
        return "redirect:/transplants";
    }

    /**
     * Завершить операцию (Успех)
     * URL: POST http://localhost:8080/transplant/complete/{id}
     * Примечание: Логирование происходит в сервисе, дублирование удалено
     */
    @PostMapping("/transplant/complete/{id}")
    public String completeTransplant(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            transplantService.completeTransplant(id);
            // Логирование уже выполняется в transplantService.completeTransplant()
            
            redirectAttributes.addFlashAttribute("successMessage", 
                    "Трансплантация успешно завершена!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", 
                    "Ошибка при завершении: " + e.getMessage());
        }
        
        return "redirect:/transplants";
    }

    /**
     * Отмена трансплантации (возврат органа в доступные)
     * URL: POST http://localhost:8080/transplant/cancel/{id}
     * Примечание: Логирование происходит в сервисе, дублирование удалено
     */
    @PostMapping("/transplant/cancel/{id}")
    public String cancelTransplant(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            transplantService.cancelTransplant(id);
            // Логирование уже выполняется в transplantService.cancelTransplant()
            
            redirectAttributes.addFlashAttribute("successMessage", 
                    "Трансплантация отменена. Орган возвращен в список доступных.");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", 
                    "Ошибка при отмене: " + e.getMessage());
        }
        
        return "redirect:/transplants";
    }

    // ========== CRUD ОПЕРАЦИИ ДЛЯ ОРГАНОВ ==========

    /**
     * Форма редактирования существующего органа
     * URL: GET http://localhost:8080/organ/edit/{id}
     */
    @GetMapping("/organ/edit/{id}")
    public String editOrgan(@PathVariable Long id, Model model) {
        Organ organ = organService.getOrganById(id);
        model.addAttribute("organ", organ);
        return "organ-form";
    }

    /**
     * Сохранение изменений органа
     * URL: POST http://localhost:8080/organ/save
     */
    @PostMapping("/organ/save")
    public String saveOrgan(@Valid @ModelAttribute Organ organ,
                           BindingResult bindingResult,
                           RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            redirectAttributes.addFlashAttribute("errorMessage", 
                    "Ошибка валидации данных. Проверьте введенные значения.");
            return "redirect:/organ/edit/" + organ.getId();
        }

        try {
            Organ savedOrgan = organService.updateOrgan(organ);
            
            String username = SecurityUtils.getCurrentUsername();
            auditLogService.logAction("UPDATE_ORGAN", 
                String.format("Обновлен орган ID: %d, Тип: %s, Донор ID: %d", 
                    savedOrgan.getId(), savedOrgan.getOrganType(), savedOrgan.getDonor().getId()),
                username);
            
            redirectAttributes.addFlashAttribute("successMessage", 
                    "Орган успешно обновлен!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", 
                    "Ошибка при сохранении: " + e.getMessage());
        }
        
        return "redirect:/organs";
    }

    /**
     * Удаление органа
     * URL: POST http://localhost:8080/organ/delete/{id}
     */
    @PostMapping("/organ/delete/{id}")
    public String deleteOrgan(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            Organ organ = organService.getOrganById(id);
            String organInfo = organ.getOrganType() + " (ID: " + organ.getId() + ")";
            
            organService.deleteOrgan(id);
            
            String username = SecurityUtils.getCurrentUsername();
            auditLogService.logAction("DELETE_ORGAN", 
                String.format("Удален орган ID: %d, Тип: %s", id, organ.getOrganType()),
                username);
            
            redirectAttributes.addFlashAttribute("successMessage", 
                    "Орган " + organInfo + " успешно удален!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", 
                    "Ошибка при удалении: " + e.getMessage());
        }
        
        return "redirect:/organs";
    }
}
