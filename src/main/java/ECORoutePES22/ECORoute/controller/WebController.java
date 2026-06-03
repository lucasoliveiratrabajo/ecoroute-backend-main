package ECORoutePES22.ECORoute.controller;

import ECORoutePES22.ECORoute.model.Reports.Report;
import ECORoutePES22.ECORoute.model.User;
import ECORoutePES22.ECORoute.service.ReportService;
import ECORoutePES22.ECORoute.service.UserService;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import java.util.List;

@Controller
@Tag(name = "Web Endpoints", description = "Endpoints for web service.")
public class WebController {

    @Autowired
    UserService userService;

    @Autowired
    ReportService reportService;

    @GetMapping("/admin")
    public String admin() {
        return "admin/login";
    }

    @GetMapping("/admin/dashboard")
    public String dashboardPage(Model model) {
        List<User> userList = userService.getAll();
        model.addAttribute("users", userList);
        return "admin/tables/users";
    }

    @GetMapping("/admin/users")
    public String userTable(Model model) {
        List<User> userList = userService.getAll();
        model.addAttribute("users", userList);
        return "admin/tables/users";
    }

    @GetMapping("/admin/reports")
    public String reportsTable(Model model) {
        List<Report> reportList = reportService.getAll();
        model.addAttribute("reports", reportList);
        return "admin/tables/reports";
    }


    @GetMapping("/admin/users/delete/{email}")
    public String deleteUser(@PathVariable String email) {
        userService.deleteUserByEmail(email);
        return "redirect:/admin/users";
    }

    @GetMapping("/admin/reports/delete/{id}")
    @Transactional
    public String deleteReport(@PathVariable Long id) {
        reportService.deleteReportByIdAdmin(id);
        return "redirect:/admin/reports";
    }
}
