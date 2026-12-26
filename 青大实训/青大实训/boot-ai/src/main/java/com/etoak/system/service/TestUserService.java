package com.etoak.system.service;
import com.etoak.system.entity.TestUser;
public interface TestUserService {
    boolean register(TestUser user);

    boolean checkUser(String username);

    boolean login(TestUser user);
}
