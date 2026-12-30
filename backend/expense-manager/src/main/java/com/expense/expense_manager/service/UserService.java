package com.expense.expense_manager.service;

import com.expense.expense_manager.dto.UserLoginRequestDto;
import com.expense.expense_manager.dto.UserRegisterRequestDto;
import com.expense.expense_manager.dto.UserResponseDto;
import com.expense.expense_manager.entity.User;
import com.expense.expense_manager.exception.DBException;
import com.expense.expense_manager.exception.UserAlreadyExistsException;
import com.expense.expense_manager.exception.UserNotFoundException;
import com.expense.expense_manager.exception.WrongPasswordException;
import com.expense.expense_manager.repository.UserRepo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class UserService {

    @Autowired
    private UserRepo userRepo;

    @Autowired
    private JwtService jwtService;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private AuthenticationManager authenticationManager;

    public List<User> allUsers()
    {
        return userRepo.findAll();
    }

    public ResponseEntity<?> register(UserRegisterRequestDto userCreds)
    {
        User user=new User();
        user.setEmailId(userCreds.getEmailId());
        user.setPassword(passwordEncoder.encode(userCreds.getPassword()));
        user.setName(userCreds.getName());
        user.setMobileNumber(userCreds.getMobileNumber());
        user.setRole(userCreds.getRole());
        User targetUser=userRepo.findById(user.getEmailId()).orElse(null);
        if(targetUser!=null)
            throw new UserAlreadyExistsException("User already exists, please login.");
        try{
            userRepo.save(user);
            return ResponseEntity.ok("User registered.");
        }
        catch(DBException e){
            throw new DBException("Database Exception");
        }
    }

    public ResponseEntity<?> login(UserLoginRequestDto userCreds)
    {
        User user=new User();
        user.setEmailId(userCreds.getEmailId());
        user.setPassword(userCreds.getPassword());

        try {
            Authentication authentication=new UsernamePasswordAuthenticationToken(user.getEmailId(),user.getPassword()); //constructor - email id is principal and password is crednetial - creates unauthenticated token
            Authentication auth = authenticationManager.authenticate(authentication); //authenticates (check securityconfig file) - checks if user exists in db and if password matches - if not catch error (fix exception)

            String token=jwtService.generateToken(user.getEmailId()); //creates jwt token (check jwtservice)

            User targetEx=userRepo.findById(userCreds.getEmailId()).orElse(null);
            UserResponseDto loggedUser=new UserResponseDto();
            if(targetEx==null)
                throw new UserNotFoundException("User Not Found.");
            loggedUser.setEmailId(targetEx.getEmailId());
            loggedUser.setName(targetEx.getName());
            loggedUser.setMobileNumber(targetEx.getMobileNumber());
            loggedUser.setRole(targetEx.getRole());
            loggedUser.setToken(token);
            return ResponseEntity.ok(loggedUser);

        } catch (BadCredentialsException ex){
            throw new WrongPasswordException("Wrong password");
        }

    }

    public ResponseEntity<?> logout(String userId)
    {
        User user=userRepo.findById(userId).orElse(null);
        if(user==null)
            throw new UserNotFoundException("User Not Found.");
        userRepo.save(user);
        return ResponseEntity.ok("Successfully logged out.");
    }
}
