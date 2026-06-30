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
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/cleaner")
@PreAuthorize("hasRole('CLEANER')")
@RequiredArgsConstructor
public class CleanerController {

    private final UserService userService;
    private final GarbageReportService reportService;
    private final NotificationService notificationService;

    private User getCurrentUser(UserDetails ud) {
        return userService.findByEmail(ud.getUsername()).orElseThrow();
    }

    @GetMapping("/dashboard")
    public String dashboard(@AuthenticationPrincipal UserDetails ud, Model model) {
        User cleaner = getCurrentUser(ud);
        model.addAttribute("cleaner", cleaner);
        model.addAttribute("activeComplaints", reportService.findActiveForCleaner(cleaner));
        model.addAttribute("allComplaints", reportService.findByCleaner(cleaner));
        model.addAttribute("unreadCount", notificationService.countUnread(cleaner));
        model.addAttribute("completedCount", reportService.findByCleaner(cleaner).stream()
            .filter(r -> r.getStatus() == GarbageReport.ReportStatus.COMPLETED).count());
        return "cleaner/dashboard";
    }

    @GetMapping("/complaints")
    public String complaints(@AuthenticationPrincipal UserDetails ud, Model model) {
        User cleaner = getCurrentUser(ud);
        model.addAttribute("reports", reportService.findByCleaner(cleaner));
        model.addAttribute("unreadCount", notificationService.countUnread(cleaner));
        return "cleaner/complaints";
    }

    @GetMapping("/complaints/{id}")
    public String viewComplaint(@PathVariable Long id,
                                @AuthenticationPrincipal UserDetails ud, Model model) {
        User cleaner = getCurrentUser(ud);
        GarbageReport report = reportService.findById(id);
        model.addAttribute("report", report);
        model.addAttribute("unreadCount", notificationService.countUnread(cleaner));
        return "cleaner/complaint-view";
    }

    @PostMapping("/complaints/{id}/start")
    public String startWork(@PathVariable Long id,
                            @RequestParam(required = false) String notes,
                            RedirectAttributes ra) {
        reportService.updateStatusByCleanerToInProgress(id, notes);
        ra.addFlashAttribute("success", "Status updated to In Progress.");
        return "redirect:/cleaner/complaints/" + id;
    }

    @PostMapping("/complaints/{id}/complete")
    public String completeWork(@PathVariable Long id,
                               @RequestParam(value = "completionImage", required = false) MultipartFile image,
                               @RequestParam(required = false) String notes,
                               RedirectAttributes ra) {
        try {
            reportService.completeReport(id, image, notes);
            ra.addFlashAttribute("success", "Complaint marked as completed. Great work!");
        } catch (Exception e) {
            ra.addFlashAttribute("error", "Failed: " + e.getMessage());
        }
        return "redirect:/cleaner/complaints/" + id;
    }

    @GetMapping("/notifications")
    public String notifications(@AuthenticationPrincipal UserDetails ud, Model model) {
        User cleaner = getCurrentUser(ud);
        notificationService.markAllRead(cleaner);
        model.addAttribute("notifications", notificationService.getUserNotifications(cleaner));
        model.addAttribute("unreadCount", 0);
        return "cleaner/notifications";
    }

    @GetMapping("/profile")
    public String profile(@AuthenticationPrincipal UserDetails ud, Model model) {
        User cleaner = getCurrentUser(ud);
        model.addAttribute("user", cleaner);
        model.addAttribute("unreadCount", notificationService.countUnread(cleaner));
        return "cleaner/profile";
    }

    @PostMapping("/profile/update")
    public String updateProfile(@AuthenticationPrincipal UserDetails ud,
                                @RequestParam String name,
                                @RequestParam String phone,
                                @RequestParam String address,
                                RedirectAttributes ra) {
        User cleaner = getCurrentUser(ud);
        cleaner.setName(name);
        cleaner.setPhone(phone);
        cleaner.setAddress(address);
        userService.saveUser(cleaner);
        ra.addFlashAttribute("success", "Profile updated.");
        return "redirect:/cleaner/profile";
    }
}
