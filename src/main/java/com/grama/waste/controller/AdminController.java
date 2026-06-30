package com.grama.waste.controller;

import com.grama.waste.entity.*;
import com.grama.waste.service.*;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/admin")
@PreAuthorize("hasRole('ADMIN')")
@RequiredArgsConstructor
public class AdminController {

    private final UserService userService;
    private final VehicleService vehicleService;
    private final GarbageReportService reportService;
    private final NotificationService notificationService;

    private User getCurrentUser(UserDetails ud) {
        return userService.findByEmail(ud.getUsername()).orElseThrow();
    }

    // ── Dashboard ──────────────────────────────────────────────────
    @GetMapping("/dashboard")
    public String dashboard(@AuthenticationPrincipal UserDetails ud, Model model) {
        model.addAttribute("adminName", getCurrentUser(ud).getName());
        model.addAttribute("totalUsers", userService.countAll());
        model.addAttribute("totalReports", reportService.countAll());
        model.addAttribute("totalVehicles", vehicleService.countAll());
        model.addAttribute("pendingReports", reportService.countByStatus(GarbageReport.ReportStatus.PENDING));
        model.addAttribute("assignedReports", reportService.countByStatus(GarbageReport.ReportStatus.ASSIGNED));
        model.addAttribute("inProgressReports", reportService.countByStatus(GarbageReport.ReportStatus.IN_PROGRESS));
        model.addAttribute("completedReports", reportService.countByStatus(GarbageReport.ReportStatus.COMPLETED));
        model.addAttribute("recentReports", reportService.findRecent());
        model.addAttribute("availableVehicles", vehicleService.countAvailable());
        long unread = notificationService.countUnread(getCurrentUser(ud));
        model.addAttribute("unreadCount", unread);
        return "admin/dashboard";
    }

    // ── Reports Management ─────────────────────────────────────────
    @GetMapping("/reports")
    public String reports(@RequestParam(required = false) String location,
                          @RequestParam(required = false) String status,
                          @AuthenticationPrincipal UserDetails ud, Model model) {
        GarbageReport.ReportStatus statusEnum = null;
        if (status != null && !status.isBlank()) {
            try { statusEnum = GarbageReport.ReportStatus.valueOf(status); } catch (Exception ignored) {}
        }
        model.addAttribute("reports", reportService.search(location, statusEnum));
        model.addAttribute("filterLocation", location);
        model.addAttribute("filterStatus", status);
        model.addAttribute("unreadCount", notificationService.countUnread(getCurrentUser(ud)));
        return "admin/reports";
    }

    @GetMapping("/reports/{id}")
    public String viewReport(@PathVariable Long id, @AuthenticationPrincipal UserDetails ud, Model model) {
        model.addAttribute("report", reportService.findById(id));
        model.addAttribute("cleaners", userService.findCleaners());
        model.addAttribute("vehicles", vehicleService.findAvailable());
        model.addAttribute("unreadCount", notificationService.countUnread(getCurrentUser(ud)));
        return "admin/report-view";
    }

    @PostMapping("/reports/{id}/assign")
    public String assignReport(@PathVariable Long id,
                               @RequestParam(required = false) Long cleanerId,
                               @RequestParam(required = false) Long vehicleId,
                               @RequestParam(required = false) String adminNotes,
                               RedirectAttributes ra) {
        try {
            reportService.assignToCleanerAndVehicle(id, cleanerId, vehicleId, adminNotes, userService);
            ra.addFlashAttribute("success", "Report assigned successfully.");
        } catch (Exception e) {
            ra.addFlashAttribute("error", "Assignment failed: " + e.getMessage());
        }
        return "redirect:/admin/reports/" + id;
    }

    @PostMapping("/reports/{id}/reject")
    public String rejectReport(@PathVariable Long id,
                               @RequestParam(required = false) String adminNotes,
                               RedirectAttributes ra) {
        reportService.rejectReport(id, adminNotes);
        ra.addFlashAttribute("success", "Report rejected.");
        return "redirect:/admin/reports";
    }

    @PostMapping("/reports/{id}/delete")
    public String deleteReport(@PathVariable Long id, RedirectAttributes ra) {
        reportService.deleteReport(id);
        ra.addFlashAttribute("success", "Report deleted.");
        return "redirect:/admin/reports";
    }

    // ── User Management ────────────────────────────────────────────
    @GetMapping("/users")
    public String users(@AuthenticationPrincipal UserDetails ud, Model model) {
        model.addAttribute("users", userService.findAll());
        model.addAttribute("unreadCount", notificationService.countUnread(getCurrentUser(ud)));
        return "admin/users";
    }

    @GetMapping("/users/add")
    public String addUserForm(@AuthenticationPrincipal UserDetails ud, Model model) {
        model.addAttribute("user", new User());
        model.addAttribute("unreadCount", notificationService.countUnread(getCurrentUser(ud)));
        return "admin/user-form";
    }

    @PostMapping("/users/save")
    public String saveUser(@ModelAttribute User user, RedirectAttributes ra) {
        try {
            if (user.getId() == null) {
                userService.registerUser(user);
            } else {
                userService.updateUser(user.getId(), user);
            }
            ra.addFlashAttribute("success", "User saved successfully.");
        } catch (Exception e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/admin/users";
    }

    @GetMapping("/users/{id}/edit")
    public String editUser(@PathVariable Long id, @AuthenticationPrincipal UserDetails ud, Model model) {
        model.addAttribute("user", userService.findById(id).orElseThrow());
        model.addAttribute("unreadCount", notificationService.countUnread(getCurrentUser(ud)));
        return "admin/user-form";
    }

    @PostMapping("/users/{id}/toggle")
    public String toggleUser(@PathVariable Long id, RedirectAttributes ra) {
        userService.toggleUserStatus(id);
        ra.addFlashAttribute("success", "User status updated.");
        return "redirect:/admin/users";
    }

    @PostMapping("/users/{id}/delete")
    public String deleteUser(@PathVariable Long id, RedirectAttributes ra) {
        userService.deleteUser(id);
        ra.addFlashAttribute("success", "User deleted.");
        return "redirect:/admin/users";
    }

    // ── Vehicle Management ─────────────────────────────────────────
    @GetMapping("/vehicles")
    public String vehicles(@AuthenticationPrincipal UserDetails ud, Model model) {
        model.addAttribute("vehicles", vehicleService.findAll());
        model.addAttribute("unreadCount", notificationService.countUnread(getCurrentUser(ud)));
        return "admin/vehicles";
    }

    @GetMapping("/vehicles/add")
    public String addVehicleForm(@AuthenticationPrincipal UserDetails ud, Model model) {
        model.addAttribute("vehicle", new Vehicle());
        model.addAttribute("unreadCount", notificationService.countUnread(getCurrentUser(ud)));
        return "admin/vehicle-form";
    }

    @PostMapping("/vehicles/save")
    public String saveVehicle(@ModelAttribute Vehicle vehicle, RedirectAttributes ra) {
        vehicleService.save(vehicle);
        ra.addFlashAttribute("success", "Vehicle saved.");
        return "redirect:/admin/vehicles";
    }

    @GetMapping("/vehicles/{id}/edit")
    public String editVehicle(@PathVariable Long id, @AuthenticationPrincipal UserDetails ud, Model model) {
        model.addAttribute("vehicle", vehicleService.findById(id).orElseThrow());
        model.addAttribute("unreadCount", notificationService.countUnread(getCurrentUser(ud)));
        return "admin/vehicle-form";
    }

    @PostMapping("/vehicles/{id}/delete")
    public String deleteVehicle(@PathVariable Long id, RedirectAttributes ra) {
        vehicleService.delete(id);
        ra.addFlashAttribute("success", "Vehicle deleted.");
        return "redirect:/admin/vehicles";
    }

    // ── Analytics ─────────────────────────────────────────────────
    @GetMapping("/analytics")
    public String analytics(@AuthenticationPrincipal UserDetails ud, Model model) {
        model.addAttribute("totalReports", reportService.countAll());
        model.addAttribute("pendingReports", reportService.countByStatus(GarbageReport.ReportStatus.PENDING));
        model.addAttribute("assignedReports", reportService.countByStatus(GarbageReport.ReportStatus.ASSIGNED));
        model.addAttribute("inProgressReports", reportService.countByStatus(GarbageReport.ReportStatus.IN_PROGRESS));
        model.addAttribute("completedReports", reportService.countByStatus(GarbageReport.ReportStatus.COMPLETED));
        model.addAttribute("rejectedReports", reportService.countByStatus(GarbageReport.ReportStatus.REJECTED));
        model.addAttribute("totalCitizens", userService.countByRole(User.Role.CITIZEN));
        model.addAttribute("totalCleaners", userService.countByRole(User.Role.CLEANER));
        model.addAttribute("totalVehicles", vehicleService.countAll());
        model.addAttribute("availableVehicles", vehicleService.countAvailable());
        model.addAttribute("unreadCount", notificationService.countUnread(getCurrentUser(ud)));
        return "admin/analytics";
    }
}
