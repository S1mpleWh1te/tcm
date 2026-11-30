<script setup lang="ts">
import { getCurrentInstance, ref } from 'vue';
import { useUserStore } from '../store';
import { message } from 'ant-design-vue';
const pinia = useUserStore();

const instance = getCurrentInstance();

const proxy = instance?.appContext.config.globalProperties;

const loginForm = ref({
  account:'',
  password:''
})

const loading = ref(false)

function login(){
  if(!loginForm.value.account || !loginForm.value.password){
    message.warning('请输入账号和密码');
    return;
  }
  loading.value = true;
  proxy?.$axios.post('/api/login',loginForm.value)
    .then((res:any) => {
      if(res.data.token && res.data.msg == ''){
        // 必须先写入 store（含 token），否则路由守卫会把跳转拦回登录页
        pinia.setUser(res.data.displayName, res.data.account, res.data.token);
        message.success('登陆成功');
        proxy?.$router.push('/index')
      }else message.error(res.data.msg || '登陆失败')
    })
    .catch((error:any) => {
      message.error(error?.response?.data?.msg || '登陆失败，请稍后重试')
    })
    .finally(() => { loading.value = false })
}
</script>

<template>
  <div class="mainPage">
    <div class="loginForm">
      <p style="text-align: center; font-size: large;color: #000;padding-top: 30px;">康愈计划</p>

      <a-form
        layout="vertical"
        name="basic"
        autocomplete="off"
        style="margin-left:40px;margin-right: 40px;"
    >
        <a-form-item
        label="账号"
        name="account"
        >
        <a-input v-model:value="loginForm.account"/>
        </a-form-item>

        <a-form-item
        label="密码"
        name="password"
        >
        <a-input-password v-model:value="loginForm.password" @pressEnter="login" />
        </a-form-item>
    </a-form>

    <a-button type="primary" html-type="submit" :loading="loading" style="margin: auto;" @click="login">登录</a-button>
    </div>
  </div>
</template>

<style scoped>

.mainPage{
    background-color: rgb(85, 130, 158);
    background-size: cover;
    width: 100%;
    height: 100vh;
}

.loginForm{
    text-align: center; /*让div内部文字居中*/
	background-color: white;
	border-radius: 10px;
	width: 400px;
	height: 350px;
	margin: auto;
	position: absolute;
	top: 0;
	left: 0;
	right: 0;
	bottom: 0;
}
</style>
