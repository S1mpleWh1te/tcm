<script setup lang="ts">
import { getCurrentInstance, Ref, ref } from 'vue';
import { message, TableProps } from 'ant-design-vue';
import { useUserStore } from '../store';
import { buildQueryUrl } from '../utils/query';
const pinia = useUserStore();

interface RevokeSearch{
  beginTime:string,
  endTime:string,
  account: string,
  cardId: string,
  current: number,
  pageSize: number,
  revokeType:string
}

interface RevokeInfo{
  id:number,
  memberAccount:string,
  name:string,
  cardId:string,
  consumePrice:string
  beforeBalance:string,
  afterBalance:string,
  recordTime:string,
  recordTimeBin:number,
  revokeType:string
}

const instance = getCurrentInstance();

const proxy = instance?.appContext.config.globalProperties;

const revokeSearch:Ref<RevokeSearch> = ref<RevokeSearch>({
  beginTime:'',
  endTime:'',
  account: '',
  cardId: '',
  revokeType:'',
  current: 1,
  pageSize: 10,
})

const dataSources= ref<Array<RevokeInfo>>([])

const columns = [
  {
    title: '账号',
    dataIndex: 'memberAccount',
    align:'center',
    width:'15%'
  },
  {
    title: '名称',
    dataIndex: 'name',
    align:'center',
    width:'10%'
  },
  {
    title: '医保卡号',
    dataIndex: 'cardId',
    align:'center',
    width:'15%'
  },
  {
    title: '撤销类型',
    dataIndex: 'revokeType',
    align:'center',
    width:'10%'
  },
  {
    title: '撤销前余额',
    dataIndex: 'beforeBalance',
    align:'center',
    width:'10%'
  },
  {
    title: '撤销后余额',
    dataIndex: 'afterBalance',
    align:'center',
    width:'10%'
  },
  {
    title: '撤销时间',
    dataIndex: 'recordTime',
    align:'center',
    width:'20%'
  },
  {
    title: '操作人',
    dataIndex: 'operator',
    align:'center',
    width:'10%'
  },
]

const pagination = ref({
  total: 0,
  current: 1,
  pageSize: 10,
});

const tableChange: TableProps['onChange'] = 
  (
    _pag:any,
    _filters: any,
    _sorter: any,
  ) => {
    revokeSearch.value.current = _pag.current;
    revokeSearch.value.pageSize = _pag.pageSize;

    search(false);
}

const changeTime = (_value:any, dateString:any) => {
    revokeSearch.value.beginTime = dateString[0];
    revokeSearch.value.endTime = dateString[1];
}

function search(bool:boolean){
 if(bool)
 revokeSearch.value.current = 1;

 if(revokeSearch.value.revokeType == undefined)
 revokeSearch.value.revokeType = '';

 proxy?.$axios.get(buildQueryUrl('/api/revoke', {
    currUserAccount: pinia.account,
    currToken: pinia.token,
    current: revokeSearch.value.current,
    pageSize: revokeSearch.value.pageSize,
    account: revokeSearch.value.account,
    cardId: revokeSearch.value.cardId,
    beginTime: revokeSearch.value.beginTime,
    endTime: revokeSearch.value.endTime,
    revokeType: revokeSearch.value.revokeType,
  }))
    .then((res:any) => {
      if(res.status == 200){
        if(bool) message.success('查询成功');
        dataSources.value = res.data.records;
        revokeSearch.value.current = res.data.current;
        revokeSearch.value.pageSize = res.data.size;
        pagination.value.total = res.data.total;
        pagination.value.current = res.data.current;
        pagination.value.pageSize = res.data.size;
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

// 进入页面时按默认查询条件自动查询
search(false);
</script>

<template>
<div>
<div class="publicHeader">
    
  <a-form
    :model="revokeSearch"
    name="horizontal_member"
    layout="inline"
  >
  <a-form-item
      label="时间"
      name="account"
    >
    <a-range-picker
      format="YYYY-MM-DD"
      @change="changeTime"
    />
    </a-form-item>
    <a-form-item
      label="账号"
      name="account"
    >
      <a-input v-model:value="revokeSearch.account" />
    </a-form-item>

    <a-form-item
      label="医保卡"
      name="cardId"
    >
      <a-input v-model:value="revokeSearch.cardId" />
    </a-form-item>

    <a-form-item
      label="撤销类型"
      name="revokeType"
    >
    <a-select
      ref="select"
      allow-clear
      style="width: 200px"
      v-model:value="revokeSearch.revokeType"
    >
      <a-select-option value="消费">消费</a-select-option>
      <a-select-option value="充值">充值</a-select-option>
    </a-select>
    </a-form-item>

    <a-form-item>
      <a-button type="primary" @click="search(true)">查询</a-button>
    </a-form-item>
  </a-form>
</div>

<div class="publicContent">
  <a-table 
    :columns="columns"
    :data-source="dataSources"
    :pagination="pagination"
    @change="tableChange"
    size="small"
    bordered
    style="text-align: center;"
  >
  </a-table>
</div>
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
</style>
