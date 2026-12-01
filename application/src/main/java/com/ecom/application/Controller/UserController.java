package com.ecom.application.Controller;

//import org.apache.catalina.User;

import com.ecom.application.Model.User;
import com.ecom.application.Service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;


@RestController
@RequiredArgsConstructor
@RequestMapping("/api/users")
public class UserController {

    /* There are multiple ways of wired
    *
    * 1) @Autowired -
    * 2) Constructors
    * 3) @RequiredArgConstructor --> Current one
    *
    * */

    private final UserService userService;

    @GetMapping
    public ResponseEntity<List<User>> getAllUsers(){

        return new ResponseEntity<>(userService.fetchAllUsers(), HttpStatus.OK);
    }

    // To get user using the dynamic generated ID
     @GetMapping("/{id}")

//    @RequestMapping(value = "/api/users", method = RequestMethod.GET)
    public ResponseEntity<User> getUser(@PathVariable Long id){

        return userService.fetchUser(id)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }



    @PostMapping
    public ResponseEntity<String> createUser(@RequestBody User user){
        userService.addUser(user);
        return ResponseEntity.ok("User Added Successfully");
    }

    @PutMapping("/{id}")
    public ResponseEntity<String> updateUser(@PathVariable Long id,
                                             @RequestBody User updatedUser){
        boolean updated = userService.updateUser(id, updatedUser);

        if (updated)
            return ResponseEntity.ok("User Updated Successfully");
        return ResponseEntity.notFound().build();
    }

}
