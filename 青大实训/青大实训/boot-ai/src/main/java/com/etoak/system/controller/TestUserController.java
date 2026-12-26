package com.etoak.system.controller;
import com.etoak.system.entity.TestUser;
import com.etoak.system.service.TestUserService;
import com.etoak.system.vo.ResultVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;


@RestController
@RequestMapping("/TestUser")

public class TestUserController {

    @Autowired
    TestUserService service;
   @PostMapping ("/register")
   public ResultVO register(@RequestBody TestUser user){
       boolean flag=service.register(user);
       return flag?ResultVO.success():ResultVO.failed();
   }
   @GetMapping("/checkUser")
    public ResultVO checkUser(String username){
        boolean flag=service.checkUser(username);
        return flag?ResultVO.success():ResultVO.failed();
    }

    @GetMapping("/login")
    public ResultVO login(TestUser user){
        boolean flag=service.login(user);
        return flag?ResultVO.success():ResultVO.failed();
    }
}
