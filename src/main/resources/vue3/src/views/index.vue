<script setup lang="ts">
import { h, ref, getCurrentInstance} from 'vue';
import { CrownFilled, DollarCircleFilled,LikeFilled,IdcardFilled, DeleteFilled,DatabaseFilled,RiseOutlined } from '@ant-design/icons-vue';
import { MenuProps, message } from 'ant-design-vue'
import { useUserStore } from '../store';
import { buildQueryUrl } from '../utils/query';

interface EditForm{
  account:string,
  oldPassword:string,
  newPassword:string
}

const instance = getCurrentInstance();
const proxy = instance?.appContext.config.globalProperties;
const pinia = useUserStore();
const currentRoute = proxy?.$router.currentRoute.value.name as string
const current = ref<string[]>([currentRoute]);

const editPasswordVisible = ref<boolean>(false);

const editForm = ref<EditForm>({
  account:'',
  oldPassword:'',
  newPassword:''
})

const items = ref<MenuProps['items']>([
  {
    key: 'member',
    icon: () => h(CrownFilled),
    label: '会员信息',
    title: '会员信息',
  },{
    key: 'consumeRecord',
    icon: () => h(DollarCircleFilled),
    label: '消费记录',
    title: '消费记录',
  },
  {
    key: 'rechargeRecord',
    icon: () => h(LikeFilled),
    label: '充值记录',
    title: '充值记录',
  },
  {
    key: 'revokeRecord',
    icon: () => h(DeleteFilled),
    label: '撤销记录',
    title: '撤销记录',
  },
  {
    key: 'programInfo',
    icon: () => h(DatabaseFilled),
    label: '项目信息',
    title: '项目信息',
  },
  {
    key: 'user',
    icon: () => h(IdcardFilled),
    label: '用户信息',
    title: '用户信息',
  },{
    key: 'changeRecord',
    icon: () => h(RiseOutlined),
    label: '调价信息',
    title: '调价信息',
  },
]);

function push(val:any){
  proxy?.$router.push(val.key)
}

function logout(){
  // 通知后端删除当前 token，避免退出后 token 仍可被继续使用
  proxy?.$axios.post(buildQueryUrl('/api/login/logout', {
    currUserAccount: pinia.account,
    currToken: pinia.token,
  })).finally(() => {
    pinia.account = '';
    pinia.user = '';
    pinia.token = '';
    message.success('退出登陆成功')
    proxy?.$router.push('/')
  })
}

function editPassword(){
  editForm.value.account = pinia.account;
  proxy?.$axios.put(buildQueryUrl('/api/account/edit/password', {
    currUserAccount: pinia.account,
    currToken: pinia.token,
    account: editForm.value.account,
    oldPassword: editForm.value.oldPassword,
    newPassword: editForm.value.newPassword,
  }))
    .then((res:any) => {
      if(res.data){
        message.success('修改成功');
        
        clearEditForm();
        pinia.account = '';
        pinia.user = '';
        pinia.token = '';
        proxy?.$router.push('/')
      }else message.error('修改失败');
    }).catch(function (error:any) {
      if(error.response.status == 500){
        message.warn('身份信息已过期');
        pinia.account = '';
        pinia.user = '';
        pinia.token = '';
        proxy?.$router.push('/')
      }
    });
}

function clearEditForm(){
  editForm.value.account = '';
  editForm.value.newPassword = '';
  editForm.value.oldPassword = ''

  editPasswordVisible.value = false;
}
</script>

<template>
    <a-layout class="main">
      <a-layout-header >
        <a-flex justify="space-between" align="center">
        <a-menu 
          v-model:selectedKeys="current"
          mode="horizontal" 
          theme="dark" 
          :items="items" 
          @select="(val:any) => push(val)" />
        <!-- <div style="width:50px; text-align: center; font-size: 16px; color: white;">{{ pinia.user }}</div> -->

        <a-popover trigger="click" placement="bottom">
          <template #content style="width: 150px;">
            <a-button type="text" block @click="() => editPasswordVisible = true">修改密码</a-button>
            <a-button type="text" block @click="logout">退出登录</a-button>
          </template>
          <a-button type="text" style="color:white">{{ pinia.user }}</a-button>
        </a-popover>
        </a-flex>
      </a-layout-header>
      <a-layout-content style="background-color:whitesmoke;min-height: auto;">
        <router-view></router-view>

        <a-modal class="modal" v-model:open="editPasswordVisible" title="修改密码" @ok="editPassword" @cancel="clearEditForm">
          <a-form>

            <a-form-item label="旧密码">
              <a-input-password v-model:value="editForm.oldPassword"/>
            </a-form-item>

            <a-form-item label="密码">
              <a-input-password v-model:value="editForm.newPassword"/>
            </a-form-item>
          </a-form>
        </a-modal>
      </a-layout-content>
    </a-layout>
</template>

<style scoped>

.main{
    background-size: cover;
    width: 100%;
    height: 100vh;
}
.modal .ant-form-item{
  margin: 20px;
}
</style>
