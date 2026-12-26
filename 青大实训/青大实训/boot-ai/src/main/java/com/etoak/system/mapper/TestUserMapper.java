package com.etoak.system.mapper;

import com.etoak.system.entity.TestUser;

public interface TestUserMapper {
    int addUser(TestUser user);

    TestUser checkUser(String username);
    TestUser login(TestUser user);
}
