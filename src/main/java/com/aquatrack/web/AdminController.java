package com.aquatrack.web;

import com.aquatrack.model.Account;
import com.aquatrack.service.AccountService;
import com.aquatrack.service.DaySummary;
import com.aquatrack.service.WaterService;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/admin")
public class AdminController {

    private final AccountService accountService;
    private final WaterService waterService;

    public AdminController(AccountService accountService, WaterService waterService) {
        this.accountService = accountService;
        this.waterService = waterService;
    }

    @GetMapping
    public String dashboard(Model model) {
        List<Account> users = accountService.searchUsers("");
        Map<Long, Integer> totals = waterService.todayTotalsByAccount();
        long active = users.stream().filter(u -> totals.containsKey(u.getId())).count();
        long goalMet = users.stream()
                .filter(u -> totals.getOrDefault(u.getId(), 0) >= u.getDailyGoalMl()).count();
        int volume = users.stream().mapToInt(u -> totals.getOrDefault(u.getId(), 0)).sum();

        model.addAttribute("userCount", accountService.countUsers());
        model.addAttribute("activeToday", active);
        model.addAttribute("goalMetToday", goalMet);
        model.addAttribute("litresToday", volume / 1000.0);
        model.addAttribute("users", users.stream()
                .filter(u -> totals.containsKey(u.getId())).toList());
        model.addAttribute("totals", totals);
        return "admin/dashboard";
    }

    @GetMapping("/users")
    public String users(@RequestParam(defaultValue = "") String q, Model model) {
        model.addAttribute("users", accountService.searchUsers(q));
        model.addAttribute("totals", waterService.todayTotalsByAccount());
        model.addAttribute("q", q);
        return "admin/users";
    }

    @GetMapping("/users/{id}")
    public String userDetail(@PathVariable Long id, Model model) {
        Account user = accountService.getUser(id);
        List<DaySummary> days = new ArrayList<>(waterService.lastDays(user, 14));
        Collections.reverse(days);
        model.addAttribute("user", user);
        model.addAttribute("days", days);
        model.addAttribute("streak", waterService.streak(user));
        return "admin/user-detail";
    }

    @PostMapping("/users/{id}/toggle")
    public String toggle(@PathVariable Long id, RedirectAttributes redirect) {
        accountService.toggleEnabled(id);
        redirect.addFlashAttribute("message", "Account status updated");
        return "redirect:/admin/users/" + id;
    }

    @PostMapping("/users/{id}/delete")
    public String delete(@PathVariable Long id, RedirectAttributes redirect) {
        accountService.deleteUser(id);
        redirect.addFlashAttribute("message", "User deleted");
        return "redirect:/admin/users";
    }
}
