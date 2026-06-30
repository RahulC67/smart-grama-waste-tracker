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
@RequestMapping("/citizen")
@PreAuthorize("hasRole('CITIZEN')")
@RequiredArgsConstructor
public class CitizenController {

    private final UserService userService;
    private final GarbageReportService reportService;
    private final NotificationService notificationService;

    private User getCurrentUser(UserDetails ud) {
        return userService.findByEmail(ud.getUsername()).orElseThrow();
    }

    @GetMapping("/dashboard")
    public String dashboard(@AuthenticationPrincipal UserDetails ud, Model model) {
        User citizen = getCurrentUser(ud);
        model.addAttribute("citizen", citizen);
        model.addAttribute("myReports", reportService.findByCitizen(citizen));
        model.addAttribute("totalComplaints", reportService.countByCitizen(citizen));
        model.addAttribute("pendingCount", reportService.findByCitizen(citizen).stream()
            .filter(r -> r.getStatus() == GarbageReport.ReportStatus.PENDING).count());
        model.addAttribute("completedCount", reportService.findByCitizen(citizen).stream()
            .filter(r -> r.getStatus() == GarbageReport.ReportStatus.COMPLETED).count());
        model.addAttribute("notifications", notificationService.getUnreadNotifications(citizen));
        model.addAttribute("unreadCount", notificationService.countUnread(citizen));
        return "citizen/dashboard";
    }

    @GetMapping("/complaints/new")
    public String newComplaint(@AuthenticationPrincipal UserDetails ud, Model model) {
        model.addAttribute("report", new GarbageReport());
        model.addAttribute("unreadCount", notificationService.countUnread(getCurrentUser(ud)));
        return "citizen/complaint-form";
    }

    @PostMapping("/complaints/submit")
    public String submitComplaint(@AuthenticationPrincipal UserDetails ud,
                                  @RequestParam String description,
                                  @RequestParam String location,
                                  @RequestParam(required = false) Double latitude,
                                  @RequestParam(required = false) Double longitude,
                                  @RequestParam(value = "image", required = false) MultipartFile image,
                                  RedirectAttributes ra) {
        try {
            User citizen = getCurrentUser(ud);
            GarbageReport report = GarbageReport.builder()
                .description(description)
                .location(location)
                .latitude(latitude)
                .longitude(longitude)
                .citizen(citizen)
                .build();
            reportService.submitComplaint(report, image);
            ra.addFlashAttribute("success", "Complaint submitted successfully! We will assign a cleaner soon.");
        } catch (Exception e) {
            ra.addFlashAttribute("error", "Failed to submit: " + e.getMessage());
        }
        return "redirect:/citizen/dashboard";
    }

    @GetMapping("/complaints/{id}")
    public String viewComplaint(@PathVariable Long id,
                                @AuthenticationPrincipal UserDetails ud, Model model) {
        User citizen = getCurrentUser(ud);
        GarbageReport report = reportService.findById(id);
        if (!report.getCitizen().getId().equals(citizen.getId())) {
            return "redirect:/citizen/dashboard";
        }
        model.addAttribute("report", report);
        model.addAttribute("unreadCount", notificationService.countUnread(citizen));
        return "citizen/complaint-view";
    }

    @GetMapping("/complaints")
    public String myComplaints(@AuthenticationPrincipal UserDetails ud, Model model) {
        User citizen = getCurrentUser(ud);
        model.addAttribute("reports", reportService.findByCitizen(citizen));
        model.addAttribute("unreadCount", notificationService.countUnread(citizen));
        return "citizen/complaints";
    }

    @GetMapping("/notifications")
    public String notifications(@AuthenticationPrincipal UserDetails ud, Model model) {
        User citizen = getCurrentUser(ud);
        notificationService.markAllRead(citizen);
        model.addAttribute("notifications", notificationService.getUserNotifications(citizen));
        model.addAttribute("unreadCount", 0);
        return "citizen/notifications";
    }

    @GetMapping("/profile")
    public String profile(@AuthenticationPrincipal UserDetails ud, Model model) {
        User citizen = getCurrentUser(ud);
        model.addAttribute("user", citizen);
        model.addAttribute("unreadCount", notificationService.countUnread(citizen));
        return "citizen/profile";
    }

    @PostMapping("/profile/update")
    public String updateProfile(@AuthenticationPrincipal UserDetails ud,
                                @RequestParam String name,
                                @RequestParam String phone,
                                @RequestParam String address,
                                RedirectAttributes ra) {
        User citizen = getCurrentUser(ud);
        citizen.setName(name);
        citizen.setPhone(phone);
        citizen.setAddress(address);
        userService.saveUser(citizen);
        ra.addFlashAttribute("success", "Profile updated.");
        return "redirect:/citizen/profile";
    }
}
