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

function login(){
  proxy?.$axios.post('/api/login',loginForm.value)
    .then((res:any) => {
      if(res.data.msg == ''){
        message.success('登陆成功');
        proxy?.$router.push('/index')
        pinia.setUser(res.data.displayName, res.data.account, res.data.token);
      }else message.error('登陆失败')
    })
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
        <a-input-password v-model:value="loginForm.password"  />
        </a-form-item>
    </a-form>

    <a-button type="primary" html-type="submit" style="margin: auto;" @click="login">登录</a-button>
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
