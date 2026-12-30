package com.expense.expense_manager.service;

import com.expense.expense_manager.dto.ByDateDto;
import com.expense.expense_manager.dto.ByTypeDto;
import com.expense.expense_manager.dto.ExpenseInputDto;
import com.expense.expense_manager.dto.IdDto;
import com.expense.expense_manager.entity.ExMg;
import com.expense.expense_manager.entity.User;
import com.expense.expense_manager.exception.DBException;
import com.expense.expense_manager.exception.ExpenseNotFoundException;
import com.expense.expense_manager.exception.UserNotFoundException;
import com.expense.expense_manager.repository.ExMgRepo;
import com.expense.expense_manager.repository.UserRepo;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import java.time.LocalDate;

@Service
@Slf4j
public class ExMgService {

    @Autowired
    ExMgRepo repo;
    @Autowired
    UserRepo userRepo;

    public ResponseEntity<?> getAllExpenses(String userId)
    {
        return ResponseEntity.ok(repo.findAllByEmailId(userId));
    }

    public ResponseEntity<?> getByDate(ByDateDto date)
    {
        return ResponseEntity.ok(repo.findByDateAndEmailId(date.getDate(), date.getEmailId()));
    }

    public ResponseEntity<?> getByType(ByTypeDto expenseType)
    {
        return ResponseEntity.ok(repo.findByTypeAndEmailId(expenseType.getType(), expenseType.getEmailId()));
    }

    public ResponseEntity<?> addExpense(ExpenseInputDto ex)
    {
        User user=userRepo.findById(ex.getEmailId()).orElse(null);
        if(user==null)
            throw new UserNotFoundException("User Not Found.");
        ExMg exMg = new ExMg();
        exMg.setDate(LocalDate.now());
        exMg.setEmailId(ex.getEmailId());
        exMg.setCategory(ex.getCategory());
        exMg.setAmount(ex.getAmount());
        exMg.setTitle(ex.getTitle());
        exMg.setDescription(ex.getDescription());
        exMg.setType(ex.getType());
        try{
            repo.save(exMg);
            return ResponseEntity.ok("Expense added.");
        }
        catch(DBException e){
            throw new DBException("Database Exception");
        }
    }

    public ResponseEntity<?> updateExpense(ExpenseInputDto ex)
    {
        ExMg expense=new ExMg();
        expense.setEmailId(ex.getEmailId());
        expense.setId(ex.getId());
        expense.setDescription(ex.getDescription());
        expense.setTitle(ex.getTitle());
        expense.setCategory(ex.getCategory());
        expense.setAmount(ex.getAmount());
        expense.setType(ex.getType());
        ExMg targetExpense=repo.findById(expense.getId()).orElse(null);
        if(targetExpense==null)
            throw new ExpenseNotFoundException("Expense not found to update");
        expense.setDate(LocalDate.now());
        try{
            repo.save(expense);
            return ResponseEntity.ok("Expense updated.");
        }
        catch(Exception e){
            log.error(e.getMessage());
            throw new DBException("Database Exception");
        }
    }

    public ResponseEntity<?> deleteExpense(IdDto ex)
    {
        ExMg expense=new ExMg();
        expense.setId(ex.getId());
        ExMg targetExpense=repo.findById(expense.getId()).orElse(null);
        if(targetExpense==null)
            throw  new ExpenseNotFoundException("Expense not found to delete");
        repo.delete(expense);
        return ResponseEntity.ok("Expense deleted");
    }

}

