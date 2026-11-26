<script setup lang="ts">
import { message } from 'ant-design-vue';
import {  getCurrentInstance, Ref, ref } from 'vue';
import { useUserStore } from '../store';
import { buildQueryUrl } from '../utils/query';
const pinia = useUserStore();

interface UserSearch{
  account: string,
}

interface UserInfo{
  account:string,
  displayName:string,
}

interface AddUserInfo{
  account:string,
  password:string,
  username:string,
}

const instance = getCurrentInstance();

const proxy = instance?.appContext.config.globalProperties;

const accountSearch:Ref<UserSearch> = ref<UserSearch>({
  account: '',
})

const dataSources= ref<Array<UserInfo>>([])

const addVisible = ref<boolean>(false);

const addForm = ref<AddUserInfo>({
  account:'',
  password:'',
  username:'',
})

const columns = [
  {
    title: '账号',
    dataIndex: 'account',
    align:'center',
    width:'40%'
  },
  {
    title: '用户名',
    dataIndex: 'displayName',
    align:'center',
    width:'40%'
  },
  {
    title: '操作',
    dataIndex: 'operation',
    align:'center',
    width:'20%'
  },
]

function search(bool:boolean){
  proxy?.$axios.get(buildQueryUrl('/api/account', {
    currUserAccount: pinia.account,
    currToken: pinia.token,
    account: accountSearch.value.account,
  }))
    .then((res:any) => {
      if(res.status == 200){
        if(bool) message.success('查询成功');
        dataSources.value = res.data;
      }else {
        if(bool) message.error('查询失败')
      }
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

function add(){
  proxy?.$axios.put(buildQueryUrl('/api/account', {
    currUserAccount: pinia.account,
    currToken: pinia.token,
  }), addForm.value)
    .then((res:any) => {
      if(res.data){
        message.success('新增成功');
        
        clearAddForm();
        search(false);
      }else message.error('新增失败');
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

function clearAddForm(){
  addForm.value.account = '';
  addForm.value.username = '';
  addForm.value.password = '';

  addVisible.value = false;
}

function deleteRow(account:string){
  proxy?.$axios.delete(buildQueryUrl('/api/account', {
    currUserAccount: pinia.account,
    currToken: pinia.token,
    account,
  }))
    .then((res:any) => {
      if(res.status == 500){
        message.warn('身份信息已过期');
        pinia.account = '';
        pinia.user = '';
        pinia.token = '';
        proxy?.$router.push('/')
      }
      if(res.data){
        message.success('删除成功');
        search(false);
      }else message.error('删除失败');
    }).catch(function (error:any) {
      message.error('删除失败', error.response.status)
    });
}

// 进入页面时按默认查询条件自动查询
search(false);
</script>

<template>
<div class="publicHeader">
  <a-form
    name="horizontal_member"
    layout="inline"
  >
    <a-form-item
      label="账号"
      name="account"
    >
      <a-input v-model:value="accountSearch.account" />
    </a-form-item>

    <a-form-item>
      <a-button type="primary" @click="search(true)">查询</a-button>
    </a-form-item>
    <a-form-item>
      <a-button type="primary" @click="() => addVisible = true">新增</a-button>
    </a-form-item>
  </a-form>
</div>

<div class="publicContent">
  <a-table 
    :columns="columns"
    :data-source="dataSources"
    size="small"
    bordered
    style="text-align: center;"
  >
  <template #bodyCell="{ column ,record}">
      <template v-if="column.dataIndex === 'operation'">
        <a-button type="link" @click="deleteRow(record.account)">删除</a-button>
      </template>
    </template>
  </a-table>

  <a-modal class="modal" :maskClosable="false" v-model:open="addVisible" title="新增用户信息" @ok="add" @cancel="clearAddForm">
    <a-form>
      <a-form-item label="账号">
        <a-input v-model:value="addForm.account"/>
      </a-form-item>

      <a-form-item label="名称">
        <a-input v-model:value="addForm.username"/>
      </a-form-item>

      <a-form-item label="密码">
        <a-input-password v-model:value="addForm.password"/>
      </a-form-item>
    </a-form>
  </a-modal>
</div>
</template>

<style scoped>
.publicHeader{
  background-color: white;
  margin: 10px 10px 10px 10px;
  border-radius: 10px;
}
.publicContent{
  background-color: white;
  margin: 10px 10px 10px 10px;
  border-radius: 10px;
}
.ant-form-item{
  margin: 10px;
}
.modal .ant-form-item{
  margin: 20px;
}
</style>
