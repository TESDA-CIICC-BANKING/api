package com.banksystem.bank.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import com.banksystem.bank.entity.User;

public interface UserRepository extends JpaRepository<User, Integer> {
    
}
