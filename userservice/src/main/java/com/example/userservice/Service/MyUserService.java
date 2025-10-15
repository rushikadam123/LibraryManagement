package com.example.userservice.Service;


import com.example.userservice.Entity.User;
import com.example.userservice.JWT.JWTService;
import com.example.userservice.Repository.UserRepository;
import com.example.userservice.controller.LoginController;
import com.example.userservice.dto.UserRequestDto;
import com.example.userservice.exceptionhandling.UserAlreadyExistsException;
import com.example.userservice.exceptionhandling.UserNotFoundException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.AuthorityUtils;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Collection;
import java.util.HashMap;
import java.util.Map;

@Service
public class MyUserService {



    @Autowired
    private UserRepository userRepository;

    @Autowired
    AuthenticationManager authManager;

    @Autowired
    com.example.userservice.JWT.JWTService JWTService;

    @Autowired
    MyUserDetails myUserDetails;

    private static final Logger logger = LoggerFactory.getLogger(MyUserService.class);


    private BCryptPasswordEncoder bCryptPasswordEncoder = new BCryptPasswordEncoder(11);

    public User registerUserInDb(User user) {
        logger.info("Entered into service class");
        user.setPassword(bCryptPasswordEncoder.encode(user.getPassword()));

        User existingUser = userRepository.findByEmail(user.getEmail());
        if (existingUser == null) {
            logger.info("Registering user in DB with email: " + user.getEmail());
            userRepository.save(user);
        } else {
            logger.error("User with email " + user.getEmail() + " already exists.");
            throw new UserAlreadyExistsException("User with email " + user.getEmail() + " already exists.");
        }

        return user;
    }


    public String authenticateUserwhileLoggin(UserRequestDto userdto) {
        Authentication authentication = authManager.authenticate(new UsernamePasswordAuthenticationToken(userdto.getUsername(), userdto.getPassword()));
        if (authentication.isAuthenticated()) {
            logger.info(" user is authenticated " );

            MyUserDetails userDetails = (MyUserDetails) authentication.getPrincipal();

            User user =  userRepository.findByUsername(userdto.getUsername());
            Map<String, Object> additionalClaims = new HashMap<>();
            additionalClaims.put("username", user.getUsername());
            additionalClaims.put("email", user.getEmail());

           //  Collection<? extends GrantedAuthority> authorities = userDetails.getAuthorities();

            additionalClaims.put("role", user.getRole());

            return JWTService.generateToken(user.getUsername(),additionalClaims);
        } else {
            return "fail to authenticate ";
        }
    }

    public String getUserEmailByUserId(int userId)
    {
        return userRepository.getUserEmailByUserId(userId);
    }


    public boolean getUserById(int id) throws Exception
    {
            logger.info(" i am in userservice class ");
        try{
            return    userRepository.existsById(id);
        }catch (Exception e){
            throw new Exception(" user not found ");
        }

       // return  userRepository.findById(id).orElseThrow(() -> new UserNotFoundException("User with ID " + id + " not found"));
    }

}
