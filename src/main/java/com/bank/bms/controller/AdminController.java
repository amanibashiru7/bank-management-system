package com.bank.bms.controller;

import com.bank.bms.dto.AccountDto;
import com.bank.bms.dto.ChangePasswordDto;
import com.bank.bms.dto.CustomerDto;
import com.bank.bms.dto.UserDto;
import com.bank.bms.entity.*;
import com.bank.bms.mapper.CustomerMapper;
import com.bank.bms.mapper.UserMapper;
import com.bank.bms.service.*;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.bank.bms.security.CustomUserDetails;
import com.bank.bms.util.AppConstants;

/** Controller for all Admin-facing screens and actions. */
@Controller
@RequestMapping("/admin")
public class AdminController {

    private final DashboardService dashboardService;
    private final UserService userService;
    private final CustomerService customerService;
    private final AccountService accountService;
    private final TransactionService transactionService;
    private final ActivityLogService activityLogService;
    private final CustomerMapper customerMapper;
    private final UserMapper userMapper;

    public AdminController(DashboardService dashboardService, UserService userService,
                          CustomerService customerService, AccountService accountService,
                          TransactionService transactionService, ActivityLogService activityLogService,
                          CustomerMapper customerMapper, UserMapper userMapper) {
        this.dashboardService = dashboardService;
        this.userService = userService;
        this.customerService = customerService;
        this.accountService = accountService;
        this.transactionService = transactionService;
        this.activityLogService = activityLogService;
        this.customerMapper = customerMapper;
        this.userMapper = userMapper;
    }

    @ModelAttribute("bankName")
    public String bankName() {
        return AppConstants.BANK_NAME;
    }

    // ---------------- Dashboard ----------------
    @GetMapping("/dashboard")
    public String dashboard(Model model) {
        model.addAttribute("stats", dashboardService.getStats());
        model.addAttribute("recentTransactions", transactionService.recent());
        model.addAttribute("recentCustomers",
                customerService.findAll(null, PageRequest.of(0, 5, Sort.by("registrationDate").descending())).getContent());
        model.addAttribute("active", "dashboard");
        return "admin/dashboard";
    }

    // ---------------- Tellers ----------------
    @GetMapping("/tellers")
    public String tellers(@RequestParam(required = false) String q,
                          @RequestParam(defaultValue = "0") int page, Model model) {
        Pageable pageable = PageRequest.of(page, AppConstants.PAGE_SIZE, Sort.by("id").descending());
        Page<User> tellers = userService.findTellers(q, pageable);
        model.addAttribute("tellers", tellers);
        model.addAttribute("q", q);
        model.addAttribute("active", "tellers");
        if (!model.containsAttribute("userDto")) {
            model.addAttribute("userDto", new UserDto());
        }
        return "admin/tellers";
    }

    @PostMapping("/tellers/save")
    public String saveTeller(@Valid @ModelAttribute("userDto") UserDto userDto,
                             BindingResult result, RedirectAttributes ra) {
        if (result.hasErrors()) {
            ra.addFlashAttribute("org.springframework.validation.BindingResult.userDto", result);
            ra.addFlashAttribute("userDto", userDto);
            ra.addFlashAttribute("openModal", true);
            ra.addFlashAttribute("error", "Please correct the errors and try again.");
            return "redirect:/admin/tellers";
        }
        try {
            if (userDto.getId() == null) {
                userService.createTeller(userDto);
                ra.addFlashAttribute("success", "Teller created successfully.");
            } else {
                userService.updateTeller(userDto.getId(), userDto);
                ra.addFlashAttribute("success", "Teller updated successfully.");
            }
        } catch (Exception e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/admin/tellers";
    }

    @GetMapping("/tellers/edit/{id}")
    public String editTeller(@PathVariable Long id, RedirectAttributes ra) {
        ra.addFlashAttribute("userDto", userMapper.toDto(userService.findById(id)));
        ra.addFlashAttribute("openModal", true);
        return "redirect:/admin/tellers";
    }

    @PostMapping("/tellers/delete/{id}")
    public String deleteTeller(@PathVariable Long id, RedirectAttributes ra) {
        try {
            userService.deleteTeller(id);
            ra.addFlashAttribute("success", "Teller deleted.");
        } catch (Exception e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/admin/tellers";
    }

    @PostMapping("/tellers/toggle/{id}")
    public String toggleTeller(@PathVariable Long id, @RequestParam boolean enabled, RedirectAttributes ra) {
        userService.setEnabled(id, enabled);
        ra.addFlashAttribute("success", "Teller status updated.");
        return "redirect:/admin/tellers";
    }

    @PostMapping("/tellers/reset-password/{id}")
    public String resetPassword(@PathVariable Long id, @RequestParam String newPassword, RedirectAttributes ra) {
        try {
            userService.resetPassword(id, newPassword);
            ra.addFlashAttribute("success", "Password reset successfully.");
        } catch (Exception e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/admin/tellers";
    }

    // ---------------- Customers ----------------
    @GetMapping("/customers")
    public String customers(@RequestParam(required = false) String q,
                            @RequestParam(defaultValue = "0") int page, Model model) {
        Pageable pageable = PageRequest.of(page, AppConstants.PAGE_SIZE, Sort.by("id").descending());
        model.addAttribute("customers", customerService.findAll(q, pageable));
        model.addAttribute("q", q);
        model.addAttribute("active", "customers");
        if (!model.containsAttribute("customerDto")) {
            model.addAttribute("customerDto", new CustomerDto());
        }
        model.addAttribute("genders", Gender.values());
        return "admin/customers";
    }

    @PostMapping("/customers/save")
    public String saveCustomer(@Valid @ModelAttribute("customerDto") CustomerDto dto,
                               BindingResult result, RedirectAttributes ra) {
        if (result.hasErrors()) {
            ra.addFlashAttribute("org.springframework.validation.BindingResult.customerDto", result);
            ra.addFlashAttribute("customerDto", dto);
            ra.addFlashAttribute("openModal", true);
            ra.addFlashAttribute("error", "Please correct the errors and try again.");
            return "redirect:/admin/customers";
        }
        try {
            if (dto.getId() == null) {
                customerService.create(dto);
                ra.addFlashAttribute("success", "Customer registered successfully.");
            } else {
                customerService.update(dto.getId(), dto);
                ra.addFlashAttribute("success", "Customer updated successfully.");
            }
        } catch (Exception e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/admin/customers";
    }

    @GetMapping("/customers/edit/{id}")
    public String editCustomer(@PathVariable Long id, RedirectAttributes ra) {
        ra.addFlashAttribute("customerDto", customerMapper.toDto(customerService.findById(id)));
        ra.addFlashAttribute("openModal", true);
        return "redirect:/admin/customers";
    }

    @GetMapping("/customers/view/{id}")
    public String viewCustomer(@PathVariable Long id, Model model) {
        Customer customer = customerService.findById(id);
        model.addAttribute("customer", customer);
        model.addAttribute("active", "customers");
        return "admin/customer-details";
    }

    @PostMapping("/customers/delete/{id}")
    public String deleteCustomer(@PathVariable Long id, RedirectAttributes ra) {
        try {
            customerService.delete(id);
            ra.addFlashAttribute("success", "Customer deleted.");
        } catch (Exception e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/admin/customers";
    }

    // ---------------- Accounts ----------------
    @GetMapping("/accounts")
    public String accounts(@RequestParam(required = false) String q,
                           @RequestParam(defaultValue = "0") int page, Model model) {
        Pageable pageable = PageRequest.of(page, AppConstants.PAGE_SIZE, Sort.by("id").descending());
        model.addAttribute("accounts", accountService.findAll(q, pageable));
        model.addAttribute("q", q);
        model.addAttribute("active", "accounts");
        model.addAttribute("customers", customerService.findAll(null, PageRequest.of(0, 1000)).getContent());
        model.addAttribute("accountTypes", AccountType.values());
        if (!model.containsAttribute("accountDto")) {
            model.addAttribute("accountDto", new AccountDto());
        }
        return "admin/accounts";
    }

    @PostMapping("/accounts/open")
    public String openAccount(@Valid @ModelAttribute("accountDto") AccountDto dto,
                              BindingResult result, RedirectAttributes ra) {
        if (result.hasErrors()) {
            ra.addFlashAttribute("error", "Please correct the errors and try again.");
            return "redirect:/admin/accounts";
        }
        try {
            accountService.openAccount(dto);
            ra.addFlashAttribute("success", "Account opened successfully.");
        } catch (Exception e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/admin/accounts";
    }

    @PostMapping("/accounts/status/{id}")
    public String changeAccountStatus(@PathVariable Long id, @RequestParam AccountStatus status,
                                      RedirectAttributes ra) {
        accountService.changeStatus(id, status);
        ra.addFlashAttribute("success", "Account status updated to " + status + ".");
        return "redirect:/admin/accounts";
    }

    // ---------------- Transactions ----------------
    @GetMapping("/transactions")
    public String transactions(@RequestParam(required = false) String q,
                               @RequestParam(defaultValue = "0") int page, Model model) {
        Pageable pageable = PageRequest.of(page, AppConstants.PAGE_SIZE, Sort.by("createdAt").descending());
        model.addAttribute("transactions", transactionService.findAll(q, pageable));
        model.addAttribute("q", q);
        model.addAttribute("active", "transactions");
        return "admin/transactions";
    }

    // ---------------- Activity logs ----------------
    @GetMapping("/logs")
    public String logs(@RequestParam(defaultValue = "0") int page, Model model) {
        Pageable pageable = PageRequest.of(page, AppConstants.PAGE_SIZE);
        model.addAttribute("logs", activityLogService.findAll(pageable));
        model.addAttribute("active", "logs");
        return "admin/logs";
    }

    // ---------------- Profile ----------------
    @GetMapping("/profile")
    public String profile(@AuthenticationPrincipal CustomUserDetails principal, Model model) {
        model.addAttribute("currentUser", principal.getUser());
        model.addAttribute("active", "profile");
        if (!model.containsAttribute("changePasswordDto")) {
            model.addAttribute("changePasswordDto", new ChangePasswordDto());
        }
        return "admin/profile";
    }

    @PostMapping("/profile/change-password")
    public String changePassword(@AuthenticationPrincipal CustomUserDetails principal,
                                 @Valid @ModelAttribute("changePasswordDto") ChangePasswordDto dto,
                                 BindingResult result, RedirectAttributes ra) {
        if (result.hasErrors()) {
            ra.addFlashAttribute("error", "Please correct the errors.");
            return "redirect:/admin/profile";
        }
        try {
            userService.changeOwnPassword(principal.getUsername(), dto);
            ra.addFlashAttribute("success", "Password changed successfully.");
        } catch (Exception e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/admin/profile";
    }
}
