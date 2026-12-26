package com.etoak.system.service.impl;
import com.etoak.system.entity.TestUser;
import com.etoak.system.mapper.TestUserMapper;
import com.etoak.system.service.TestUserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class TestUserServiceImpl implements TestUserService{
    @Autowired
    TestUserMapper mapper;

    @Override
    public boolean register(TestUser user) {
        return mapper.addUser(user)>0;
    }
    @Override
    public boolean checkUser(String username) {
        return mapper.checkUser(username)==null;
    }

    @Override
    public boolean login(TestUser user) {
        return mapper.login(user)!=null;
    }
}
