package com.managertask.student_management.service.imp;

import com.managertask.student_management.model.Users;
import com.managertask.student_management.repository.UserRepository;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@Service
public class UserServiceImpl implements UserDetailsService {

    private UserRepository userRepository;

    public UserServiceImpl(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        Users users=userRepository.findByUsername(username)
                .orElseThrow(() -> new UsernameNotFoundException("Invalid User Name"));
        return User.withUsername(username)
                .password(users.getPassword())
                .disabled(!users.isActive())
                .build();
}
}

