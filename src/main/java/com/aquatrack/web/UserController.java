package com.aquatrack.web;

import com.aquatrack.model.Account;
import com.aquatrack.model.WaterEntry;
import com.aquatrack.service.AccountService;
import com.aquatrack.service.DaySummary;
import com.aquatrack.service.WaterService;
import com.aquatrack.web.form.ProfileForm;
import jakarta.validation.Valid;
import java.security.Principal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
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

@Controller
@RequestMapping("/app")
public class UserController {

    private static final int HISTORY_DAYS = 30;

    private final AccountService accountService;
    private final WaterService waterService;

    public UserController(AccountService accountService, WaterService waterService) {
        this.accountService = accountService;
        this.waterService = waterService;
    }

    @GetMapping
    public String dashboard(Principal principal, Model model) {
        Account account = current(principal);
        List<WaterEntry> today = waterService.entriesOn(account.getId(), waterService.today());
        int total = today.stream().mapToInt(WaterEntry::getAmountMl).sum();
        List<DaySummary> week = waterService.lastDays(account, 7);

        model.addAttribute("summary", new DaySummary(waterService.today(), total, account.getDailyGoalMl()));
        model.addAttribute("remaining", Math.max(account.getDailyGoalMl() - total, 0));
        model.addAttribute("entries", today);
        model.addAttribute("week", week);
        model.addAttribute("average", (int) week.stream().mapToInt(DaySummary::totalMl).average().orElse(0));
        model.addAttribute("streak", waterService.streak(account));
        model.addAttribute("reminderMinutes", account.getReminderMinutes());
        model.addAttribute("minutesSince", waterService.minutesSince(today));
        return "user/dashboard";
    }

    @PostMapping("/entries")
    public String addEntry(Principal principal, @RequestParam(required = false) Integer amount,
                           RedirectAttributes redirect) {
        if (amount == null || amount < 50 || amount > 2000) {
            redirect.addFlashAttribute("error", "Enter an amount between 50 and 2000 ml");
        } else {
            waterService.add(current(principal), amount);
            redirect.addFlashAttribute("message", "Added " + amount + " ml");
        }
        return "redirect:/app";
    }

    @PostMapping("/entries/{id}/delete")
    public String deleteEntry(Principal principal, @PathVariable Long id,
                              @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
                              LocalDate date,
                              RedirectAttributes redirect) {
        waterService.delete(current(principal).getId(), id);
        redirect.addFlashAttribute("message", "Entry removed");
        return date == null ? "redirect:/app" : "redirect:/app/history?date=" + date;
    }

    @GetMapping("/history")
    public String history(Principal principal,
                          @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
                          LocalDate date,
                          Model model) {
        Account account = current(principal);
        List<DaySummary> days = new ArrayList<>(waterService.lastDays(account, HISTORY_DAYS));
        Collections.reverse(days);
        model.addAttribute("days", days);
        model.addAttribute("goalDays", days.stream().filter(DaySummary::isGoalMet).count());
        model.addAttribute("selected", date);
        model.addAttribute("entries", date == null ? List.of() : waterService.entriesOn(account.getId(), date));
        return "user/history";
    }

    @GetMapping("/export.csv")
    public ResponseEntity<String> export(Principal principal) {
        StringBuilder csv = new StringBuilder("date,time,amount_ml\n");
        DateTimeFormatter time = DateTimeFormatter.ofPattern("HH:mm");
        for (WaterEntry entry : waterService.allEntries(current(principal).getId())) {
            csv.append(entry.getConsumedAt().toLocalDate()).append(',')
                    .append(entry.getConsumedAt().format(time)).append(',')
                    .append(entry.getAmountMl()).append('\n');
        }
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"water-intake.csv\"")
                .contentType(MediaType.parseMediaType("text/csv"))
                .body(csv.toString());
    }

    @GetMapping("/profile")
    public String profile(Principal principal, Model model) {
        Account account = current(principal);
        ProfileForm form = new ProfileForm();
        form.setName(account.getName());
        form.setWeightKg(account.getWeightKg());
        form.setDailyGoalMl(account.getDailyGoalMl());
        form.setReminderMinutes(account.getReminderMinutes());
        model.addAttribute("form", form);
        addSuggestion(model, account);
        return "user/profile";
    }

    @PostMapping("/profile")
    public String saveProfile(Principal principal, @Valid @ModelAttribute("form") ProfileForm form,
                              BindingResult result, Model model, RedirectAttributes redirect) {
        Account account = current(principal);
        if (result.hasErrors()) {
            addSuggestion(model, account);
            return "user/profile";
        }
        accountService.updateProfile(account.getId(), form.getName(), form.getWeightKg(),
                form.getDailyGoalMl(), form.getReminderMinutes());
        redirect.addFlashAttribute("message", "Profile saved");
        return "redirect:/app/profile";
    }

    /** A common rule of thumb: about 35 ml per kg of body weight. */
    private void addSuggestion(Model model, Account account) {
        if (account.getWeightKg() != null) {
            int suggested = Math.round(account.getWeightKg() * 35 / 50f) * 50;
            model.addAttribute("suggestedGoal", Math.min(Math.max(suggested, 500), 6000));
        }
    }

    private Account current(Principal principal) {
        return accountService.getByEmail(principal.getName());
    }
}
