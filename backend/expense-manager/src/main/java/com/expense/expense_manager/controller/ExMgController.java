package com.expense.expense_manager.controller;


import com.expense.expense_manager.dto.*;
import com.expense.expense_manager.service.ExMgService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import jakarta.annotation.PostConstruct;

@RestController
@Validated
@RequestMapping("/expenseManager")
public class ExMgController {

    @Autowired
    ExMgService service;

    @PostConstruct
    public void checkControllerLoaded() {
        System.out.println("EXPENSE CONTROLLER LOADED");
    }

    @PostMapping("/get")
    public ResponseEntity<?> getAllExpenses()
    {
        String userId = SecurityContextHolder //spring security - stores current authentication details
                .getContext()
                .getAuthentication()
                .getName();
        return service.getAllExpenses(userId);
    }

    @PostMapping("/byDate")
    public ResponseEntity<?> getByDate(@RequestBody @Valid ByDateDto date)
    {
        String userId = SecurityContextHolder.getContext().getAuthentication().getName();
        date.setEmailId(userId);
        return service.getByDate(date);
    }

    @PostMapping("/byType")
    public ResponseEntity<?> getByType(@RequestBody @Valid ByTypeDto expenseType)
    {
        String userId = SecurityContextHolder.getContext().getAuthentication().getName();
        expenseType.setEmailId(userId);
        return service.getByType(expenseType);
    }

    @PostMapping("/add")
    public ResponseEntity<?> addExpense(@RequestBody @Valid ExpenseInputDto ex)
    {
        String userId = SecurityContextHolder.getContext().getAuthentication().getName();
        ex.setEmailId(userId);
        return service.addExpense(ex);
    }

    @PostMapping("/update")
    public ResponseEntity<?> updateExpense(@RequestBody @Valid ExpenseInputDto ex) throws Exception
    {
        String userId = SecurityContextHolder.getContext().getAuthentication().getName();
        ex.setEmailId(userId);
        return service.updateExpense(ex);
    }

    @PostMapping("/delete")
    public ResponseEntity<?> deleteExpense(@RequestBody IdDto ex) throws Exception
    {
        return service.deleteExpense(ex);
    }

}
