package com.gestion.admin_portfolio.users;

import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@Service
public class UserDetailsServiceImpl implements UserDetailsService {

    @Autowired(required = false)
    UsersRepository usersRepository;

    @Override
    @Transactional
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        UsersModel user = (UsersModel) usersRepository.findByUsername(username).orElseThrow(() -> new UsernameNotFoundException("Utilisateur introuvable pour le username : " + username));

        return UserDetailsImpl.build(user);
    }

}
