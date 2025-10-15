package com.example.userservice.controller;


import com.example.userservice.Entity.User;
import com.example.userservice.Service.MyUserService;
import com.example.userservice.dto.UserRequestDto;
import com.example.userservice.exceptionhandling.UserAlreadyExistsException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/user")
public class LoginController {
    @Autowired
    private MyUserService myUserService;

    private static final Logger logger = LoggerFactory.getLogger(LoginController.class);

    @PostMapping("/register-user")
    public ResponseEntity<?> register(@RequestBody User user) {
        User user1 = myUserService.registerUserInDb(user);
        try {
            logger.info(" the user we are returning is " + user1.toString());
            return new ResponseEntity<>(user,HttpStatus.CREATED);
        }
        catch (UserAlreadyExistsException e) {
            return new ResponseEntity<>(e.getMessage(), HttpStatus.BAD_REQUEST);
        } catch (Exception e) {
            return new ResponseEntity<>("An unexpected error occurred.", HttpStatus.INTERNAL_SERVER_ERROR);
        }

    }

    @GetMapping("/login")
    public String login(@RequestBody UserRequestDto user) {
        logger.info(" into login method of userservice");
        return myUserService.authenticateUserwhileLoggin(user);
    }



    @GetMapping("/getuserbyid/{userId}")
    public ResponseEntity<?> getUserById(@PathVariable int userId)  throws  Exception{
        logger.info(" into login method of userservice");


            if (myUserService.getUserById(userId) == true) {
                logger.info(" hello in if ");
                return new ResponseEntity<Boolean>(true,HttpStatus.OK);
            } else
                return new ResponseEntity<String>("user with id " + userId + " doesnt exist ",HttpStatus.OK);

    }

    @GetMapping("/getuseremailbyuserid/{userId}")
    public ResponseEntity<?> getUseremailByUserid(@PathVariable int userId)  throws  Exception{

       String email= myUserService.getUserEmailByUserId(userId);
       if(email!=null)
            return new ResponseEntity<>(email,HttpStatus.OK);
       else
           return new ResponseEntity<>(" user email not found with user id " + userId  + " " , HttpStatus.BAD_REQUEST);

    }


/// //////////////////////////////////////////////
    /// ///////////////////////////////////////////////////////
    /// /////////////////////////////////////////////////////

@GetMapping("/hello")
public String hello(HttpServletResponse response , HttpServletRequest request)
{
    logger.info(" Entered Hello ");
    return "hello world ";
}

    @GetMapping("/testingjwt")
    public String testingjwt(HttpServletResponse response , HttpServletRequest request)
    {

        return "testing jwt ";
    }

    @GetMapping("/userrole")
    public String user(HttpServletResponse response , HttpServletRequest request)
    {
        logger.info(" hello in USER endpoint");
        return "USER USER USER ";
    }

    @GetMapping("/adminrole")
    public String Admin(HttpServletResponse response , HttpServletRequest request)
    {
        logger.info(" hello in ADMIN endpoint");
        return "admin ";
    }





//    @GetMapping("/getuser/{id}")
//    public ResponseEntity<?> getUserById(@PathVariable int id) throws Exception {
//        User user = myUserService.getUserById(id);
//        if(user!=null)
//            return new ResponseEntity<>(user,HttpStatus.OK);
//        else
//            return new ResponseEntity<>("user with " + id + " Not found",HttpStatus.INTERNAL_SERVER_ERROR);
//    }


}
