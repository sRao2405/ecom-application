package com.ecom.application.Service;

import com.ecom.application.Model.User;
import com.ecom.application.Repository.UserRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class UserService {
    private final UserRepository userRepository;

//    private List<User> userList = new ArrayList<>();
//    private Long nextId = 1L;

    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public List<User> fetchAllUsers(){
        return userRepository.findAll();
    }

    // Incrementation of ID numbers
    public void addUser(User user){
        //user.setId(nextId++);
        userRepository.save(user);
    }

    public boolean updateUser(Long id, User updatedUser) {
        return userRepository.findById(id)
                .map(existingUser -> {
                    existingUser.setFirstName(updatedUser.getFirstName());
                    existingUser.setLastName(updatedUser.getLastName());
                    userRepository.save(existingUser);
                    return true;
                }).orElse(false);
    }

    public Optional<User> fetchUser(Long id) {
        return userRepository.findById(id);
    }


}
