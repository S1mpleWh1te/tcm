<script setup lang="ts">
import { message } from 'ant-design-vue';
import {  getCurrentInstance, Ref, ref } from 'vue';
import { useUserStore } from '../store';
import { buildQueryUrl } from '../utils/query';
const pinia = useUserStore();

interface ProgramSearch{
  programNo: string,
}

interface ProgramInfo{
  programNo:string,
  programName:string,
  balance:string,
}

interface AddProgramInfo{
  programNo:string,
  programName:string,
  balance:string,
}

const instance = getCurrentInstance();

const proxy = instance?.appContext.config.globalProperties;

const programSearch:Ref<ProgramSearch> = ref<ProgramSearch>({
    programNo: '',
})

const dataSources= ref<Array<ProgramInfo>>([])

const addVisible = ref<boolean>(false);

const addForm = ref<AddProgramInfo>({
  programNo:'',
  programName:'',
  balance:'',
})

const columns = [
  {
    title: '项目编号',
    dataIndex: 'programNo',
    align:'center',
    width:'25%'
  },
  {
    title: '项目名称',
    dataIndex: 'programName',
    align:'center',
    width:'25%'
  },
  {
    title: '价格',
    dataIndex: 'balance',
    align:'center',
    width:'25%'
  },
  {
    title: '操作',
    dataIndex: 'operation',
    align:'center',
    width:'25%'
  },
]

function search(bool:boolean){
  proxy?.$axios.get(buildQueryUrl('/api/program-info', {
    currUserAccount: pinia.account,
    currToken: pinia.token,
    programNo: programSearch.value.programNo,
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
  proxy?.$axios.put(buildQueryUrl('/api/program-info', {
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
  addForm.value.programNo = '';
  addForm.value.programName = '';
  addForm.value.balance = '';

  addVisible.value = false;
}

function deleteRow(programNo:string){
  proxy?.$axios.delete(buildQueryUrl('/api/program-info', {
    currUserAccount: pinia.account,
    currToken: pinia.token,
    programNo,
  }))
    .then((res:any) => {
      if(res.data){
        message.success('删除成功');
        search(false);
      }else message.error('删除失败');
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
      label="项目编号"
      name="programNo"
    >
      <a-input v-model:value="programSearch.programNo" />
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
        <a-button type="link" @click="deleteRow(record.programNo)">删除</a-button>
      </template>
    </template>
  </a-table>

  <a-modal class="modal" :maskClosable="false" v-model:open="addVisible" title="新增项目信息" @ok="add" @cancel="clearAddForm">
    <a-form>
      <a-form-item label="项目编号">
        <a-input v-model:value="addForm.programNo"/>
      </a-form-item>

      <a-form-item label="项目名称">
        <a-input v-model:value="addForm.programName"/>
      </a-form-item>

      <a-form-item label="价格">
        <a-input v-model:value="addForm.balance"/>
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
