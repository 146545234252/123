<script setup lang="ts">
import { reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { loginUser } from '@/api/user'
import { setCurrentUser } from '@/utils/auth'
const router = useRouter()

// 表单数据，与模板中的两个 el-input 通过 v-model 双向绑定
const form = reactive({
  username: '',
  password: ''
})
const loading = ref(false)

const submit = async () => {
  if (!form.username.trim() || !form.password.trim()) {
    ElMessage.warning('请输入用户名和密码')
    return
  }
  if (loading.value) {
    return
  }
  loading.value = true
  try {
    const user = await loginUser({
      username: form.username.trim(),
      password: form.password,
    })
    setCurrentUser({
      id: user.id,
      username: user.username,
      realname: user.realname,
      role: user.role,
      roleName: user.roleName,
    })
    ElMessage.success('登录成功')
    // 管理员进入用户管理，普通用户进入图书列表
    router.push(Number(user.role) === 1 ? '/home/user' : '/home/book')
  } catch (error) {
    ElMessage.error((error as Error).message || '登录失败，请稍后重试')
  } finally {
    loading.value = false
  }
}

const register = () => {
  router.push('/register')
}

const reset = () => {
  form.username = ''
  form.password = ''
}
</script>

<template>
  <div class="layout">
    <div class="login">
      
      <img src="../assets/tx.jpg" alt="" class="logo">
      <el-input v-model="form.username" style="width: 280px;" 
      placeholder="请输入用户名" type="text"></el-input>
      <el-input v-model="form.password" style="width: 280px;" 
      placeholder="请输入密码" type="password" ></el-input>
      <div class="login-bt">
        <el-button type="primary" :loading="loading" @click="submit">登录</el-button>
        <el-button type="success" @click="register">注册</el-button>
        <el-button @click="reset">重置</el-button>
      </div>
    </div>
  </div>
</template>

<style scoped>
.layout {
  height: 100%;
  width: 100%;
  background-image: url('../assets/login2.jpg');
  background-repeat: no-repeat;
  background-size: 100% 100%;
  display: flex;
  justify-content: center;
  align-items: center;
  
}
.login{
  width: 400px;
  /* 用内边距撑开高度，避免固定 300px 时小屏内容溢出 */
  padding: 24px 0;
  background-color: rgba(0, 255, 21, 0.5);
  border-radius: 15px;
  box-shadow: 10px 10px 10px rgba(255, 255, 255, 0.6);
  display: flex;
  flex-direction: column;
  justify-content: space-around;
  align-items: center;
  gap: 12px;
}
.logo{
  width: 50px;
  height: 50px;
  border-radius: 50%;
  box-shadow: 5px 5px 5px rgba(255, 255, 255, 0.9);
}
.login-bt{
  display: flex;
  justify-content: space-between;
  width: 280px;
}
</style>  
