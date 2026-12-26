<template>
<div class="layout">
    <el-steps style="width:80%;margin-top: 30px;" :active="active" finish-status="success">
      <el-step title="校验用户" />
      <el-step title="校验密码" />
      <el-step title="注册完成" />
    </el-steps>
    <div v-show="active === 0" class="reg-card">
      <el-input v-model="user.username" type="text" placeholder="请输入用户名" style="width: 280px;"></el-input>
      <el-button style="width: 280px;" type="primary" @click="checkUser">验证用户名</el-button>
    </div>
    <div v-show="active === 1" class="reg-card">
      <el-input v-model="user.realname" type="text" placeholder="请输入昵称" style="width: 280px; margin-bottom: 20px;"></el-input>
      <el-input v-model="user.password" type="password" placeholder="请输入密码" style="width: 280px; margin-bottom: 20px;"></el-input>
      <el-input v-model="user.pwd" type="password" placeholder="请再次输入密码" style="width: 280px; margin-bottom: 20px;"></el-input>
    <div style="display: flex; justify-content: space-between; width: 280px;">
        <el-button type="info" @click="active--">上一步</el-button>
        <el-button type="success" @click="submit">去注册</el-button>
    </div>
    </div>
    <div v-show="active === 3" >
        <img src="../assets/对号.svg" alt="" style="width: 100px; height: 100px;">
        <h2> <a href="/">点击跳转登录页面</a> </h2>
    </div>
</div>
</template>
<script setup lang="ts" >
import{ ElInput, ElMessage } from 'element-plus'

import { ref } from 'vue'
import axios from 'axios'
const active = ref(0)
let user = ref({
    username: '',
    realname: '',
    password: '',
    pwd: '',
    
})
const checkUser = () => {
    if (user.value.username == '') {
        ElMessage.warning('请输入用户名')
        return
    }
    //向后台发送请求，验证用户名是否存在
    axios.get("http://localhost:8080/TestUser/checkUser",{ 
      params:{
        username: user.value.username
      }
    }).then(res =>{
      if (res.data.code == 200) {
        ElMessage.success("验证成功")
        next()
      } else {
        ElMessage.error('用户名已存在')
      }
    })
}

const next = () => {
  active.value++
}
const prev = () => {
  active.value--
}
const submit = () => {
  if (user.value.realname == '' ) {
    ElMessage.warning('请输入昵称')
    return
  }
  if (user.value.password == '' ) {
    ElMessage.warning('请输入密码')
    return
  }
  
  if (user.value.password != user.value.pwd) {
    ElMessage.warning('两次密码不一致')
    return
  }
  //向后台发送请求，注册用户
  axios.post("http://localhost:8080/TestUser/register", user.value).then(res => {
    if (res.data.code == 200) {
      ElMessage.success("注册成功")
      active.value+=2
    } else {
      ElMessage.error('注册失败,请稍后重试')
    }
  })
  
}
</script>
<style scoped>
.layout {
  height: 100%;
  width: 100%;
  background-image: url('../assets/reg.jpg');
  background-repeat: no-repeat;
  background-size: 100% 100%;
  display: flex;
  flex-direction:column;
  justify-content: center; 
  align-items: center;
  gap: 200px;
}
.reg-card{
  width: 360px;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: space-around;
  gap: 20px;
  padding: 24px 100px;
}
</style>

