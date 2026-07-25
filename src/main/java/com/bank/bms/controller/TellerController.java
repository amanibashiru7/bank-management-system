package com.bank.bms.controller;

import com.bank.bms.dto.AccountDto;
import com.bank.bms.dto.ChangePasswordDto;
import com.bank.bms.dto.CustomerDto;
import com.bank.bms.dto.TransactionRequest;
import com.bank.bms.entity.*;
import com.bank.bms.mapper.CustomerMapper;
import com.bank.bms.security.CustomUserDetails;
import com.bank.bms.service.*;
import com.bank.bms.util.AppConstants;
import jakarta.validation.Valid;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/** Controller for all Teller-facing screens and actions. */
@Controller
@RequestMapping("/teller")
public class TellerController {

    private final DashboardService dashboardService;
    private final CustomerService customerService;
    private final AccountService accountService;
    private final TransactionService transactionService;
    private final UserService userService;
    private final CustomerMapper customerMapper;

    public TellerController(DashboardService dashboardService, CustomerService customerService,
                           AccountService accountService, TransactionService transactionService,
                           UserService userService, CustomerMapper customerMapper) {
        this.dashboardService = dashboardService;
        this.customerService = customerService;
        this.accountService = accountService;
        this.transactionService = transactionService;
        this.userService = userService;
        this.customerMapper = customerMapper;
    }

    @ModelAttribute("bankName")
    public String bankName() {
        return AppConstants.BANK_NAME;
    }

    @GetMapping("/dashboard")
    public String dashboard(Model model) {
        model.addAttribute("stats", dashboardService.getStats());
        model.addAttribute("recentTransactions", transactionService.recent());
        model.addAttribute("active", "dashboard");
        return "teller/dashboard";
    }

    // ---------------- Customers ----------------
    @GetMapping("/customers")
    public String customers(@RequestParam(required = false) String q,
                            @RequestParam(defaultValue = "0") int page, Model model) {
        Pageable pageable = PageRequest.of(page, AppConstants.PAGE_SIZE, Sort.by("id").descending());
        model.addAttribute("customers", customerService.findAll(q, pageable));
        model.addAttribute("q", q);
        model.addAttribute("active", "customers");
        model.addAttribute("genders", Gender.values());
        if (!model.containsAttribute("customerDto")) {
            model.addAttribute("customerDto", new CustomerDto());
        }
        return "teller/customers";
    }

    @PostMapping("/customers/save")
    public String saveCustomer(@Valid @ModelAttribute("customerDto") CustomerDto dto,
                               BindingResult result, RedirectAttributes ra) {
        if (result.hasErrors()) {
            ra.addFlashAttribute("org.springframework.validation.BindingResult.customerDto", result);
            ra.addFlashAttribute("customerDto", dto);
            ra.addFlashAttribute("openModal", true);
            ra.addFlashAttribute("error", "Please correct the errors and try again.");
            return "redirect:/teller/customers";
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
        return "redirect:/teller/customers";
    }

    @GetMapping("/customers/edit/{id}")
    public String editCustomer(@PathVariable Long id, RedirectAttributes ra) {
        ra.addFlashAttribute("customerDto", customerMapper.toDto(customerService.findById(id)));
        ra.addFlashAttribute("openModal", true);
        return "redirect:/teller/customers";
    }

    @GetMapping("/customers/view/{id}")
    public String viewCustomer(@PathVariable Long id, Model model) {
        model.addAttribute("customer", customerService.findById(id));
        model.addAttribute("active", "customers");
        return "teller/customer-details";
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
        return "teller/accounts";
    }

    @PostMapping("/accounts/open")
    public String openAccount(@Valid @ModelAttribute("accountDto") AccountDto dto,
                              BindingResult result, RedirectAttributes ra) {
        if (result.hasErrors()) {
            ra.addFlashAttribute("error", "Please correct the errors and try again.");
            return "redirect:/teller/accounts";
        }
        try {
            accountService.openAccount(dto);
            ra.addFlashAttribute("success", "Account opened successfully.");
        } catch (Exception e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/teller/accounts";
    }

    // ---------------- Transactions ----------------
    @GetMapping("/transactions")
    public String transactions(@AuthenticationPrincipal CustomUserDetails principal, Model model) {
        model.addAttribute("active", "transactions");
        model.addAttribute("txRequest", new TransactionRequest());
        return "teller/transactions";
    }

    @PostMapping("/transactions/deposit")
    public String deposit(@AuthenticationPrincipal CustomUserDetails principal,
                          @Valid @ModelAttribute("txRequest") TransactionRequest req,
                          BindingResult result, RedirectAttributes ra) {
        return handleTransaction("deposit", principal, req, result, ra);
    }

    @PostMapping("/transactions/withdraw")
    public String withdraw(@AuthenticationPrincipal CustomUserDetails principal,
                           @Valid @ModelAttribute("txRequest") TransactionRequest req,
                           BindingResult result, RedirectAttributes ra) {
        return handleTransaction("withdraw", principal, req, result, ra);
    }

    @PostMapping("/transactions/transfer")
    public String transfer(@AuthenticationPrincipal CustomUserDetails principal,
                           @Valid @ModelAttribute("txRequest") TransactionRequest req,
                           BindingResult result, RedirectAttributes ra) {
        return handleTransaction("transfer", principal, req, result, ra);
    }

    private String handleTransaction(String kind, CustomUserDetails principal, TransactionRequest req,
                                     BindingResult result, RedirectAttributes ra) {
        if (result.hasErrors()) {
            ra.addFlashAttribute("error", "Please provide a valid account number and amount.");
            return "redirect:/teller/transactions";
        }
        try {
            Transaction tx;
            String performedBy = principal.getFullName();
            switch (kind) {
                case "deposit" -> tx = transactionService.deposit(req, performedBy);
                case "withdraw" -> tx = transactionService.withdraw(req, performedBy);
                case "transfer" -> tx = transactionService.transfer(req, performedBy);
                default -> throw new IllegalArgumentException("Unknown transaction kind");
            }
            ra.addFlashAttribute("success", "Transaction successful. Reference: " + tx.getReferenceNumber());
            return "redirect:/teller/receipt/" + tx.getId();
        } catch (Exception e) {
            ra.addFlashAttribute("error", e.getMessage());
            return "redirect:/teller/transactions";
        }
    }

    @GetMapping("/receipt/{id}")
    public String receipt(@PathVariable Long id, Model model) {
        Transaction tx = transactionService.findById(id);
        Account account = accountService.findByAccountNumber(tx.getAccountNumber());
        model.addAttribute("tx", tx);
        model.addAttribute("account", account);
        model.addAttribute("customer", account.getCustomer());
        return "teller/receipt";
    }

    @GetMapping("/transactions/history")
    public String history(@RequestParam(required = false) String accountNumber, Model model) {
        model.addAttribute("active", "history");
        model.addAttribute("accountNumber", accountNumber);
        if (accountNumber != null && !accountNumber.isBlank()) {
            model.addAttribute("transactions", transactionService.findByAccount(accountNumber));
        }
        return "teller/history";
    }

    // ---------------- Profile ----------------
    @GetMapping("/profile")
    public String profile(@AuthenticationPrincipal CustomUserDetails principal, Model model) {
        model.addAttribute("currentUser", principal.getUser());
        model.addAttribute("active", "profile");
        if (!model.containsAttribute("changePasswordDto")) {
            model.addAttribute("changePasswordDto", new ChangePasswordDto());
        }
        return "teller/profile";
    }

    @PostMapping("/profile/change-password")
    public String changePassword(@AuthenticationPrincipal CustomUserDetails principal,
                                 @Valid @ModelAttribute("changePasswordDto") ChangePasswordDto dto,
                                 BindingResult result, RedirectAttributes ra) {
        if (result.hasErrors()) {
            ra.addFlashAttribute("error", "Please correct the errors.");
            return "redirect:/teller/profile";
        }
        try {
            userService.changeOwnPassword(principal.getUsername(), dto);
            ra.addFlashAttribute("success", "Password changed successfully.");
        } catch (Exception e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/teller/profile";
    }
}
