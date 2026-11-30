<script setup lang="ts">
import { getCurrentInstance, Ref, ref } from 'vue';
import { message, TableProps } from 'ant-design-vue';
import { useUserStore } from '../store';
import { buildQueryUrl } from '../utils/query';
const pinia = useUserStore();

interface MemberRechargeSearch{
  beginTime:string,
  endTime:string,
  account: string,
  cardId: string,
  current: number,
  pageSize: number,
}

interface MemberRechargeInfo{
  id:number,
  memberAccount:string,
  name:string,
  cardId:string,
  RechargePrice:string,
  beforeBalance:string,
  afterBalance:string,
  recordTime:string,
  recordTimeBin:number,
  operator:string,
}

const instance = getCurrentInstance();

const proxy = instance?.appContext.config.globalProperties;

const memberSearch:Ref<MemberRechargeSearch> = ref<MemberRechargeSearch>({
  beginTime:'',
  endTime:'',
  account: '',
  cardId: '',
  current: 1,
  pageSize: 10,
})

const dataSources= ref<Array<MemberRechargeInfo>>([])

const columns = [
  {
    title: '账号',
    dataIndex: 'memberAccount',
    align:'center',
    width:'10%'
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
    width:'10%'
  },
  {
    title: '充值金额',
    dataIndex: 'rechargePrice',
    align:'center',
    width:'10%'
  },
  {
    title: '充值前余额',
    dataIndex: 'beforeBalance',
    align:'center',
    width:'10%'
  },
  {
    title: '充值后余额',
    dataIndex: 'afterBalance',
    align:'center',
    width:'10%'
  },
  {
    title: '操作人',
    dataIndex: 'operator',
    align:'center',
    width:'10%'
  },
  {
    title: '充值时间',
    dataIndex: 'recordTime',
    align:'center',
    width:'20%'
  },
  {
    title: '操作',
    dataIndex: 'operation',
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
    memberSearch.value.current = _pag.current;
    memberSearch.value.pageSize = _pag.pageSize;

    search(false);
}

const changeTime = (_value:any, dateString:any) => {
    memberSearch.value.beginTime = dateString[0];
    memberSearch.value.endTime = dateString[1];
}

function search(bool:boolean){
 if(bool)
 memberSearch.value.current = 1;

 proxy?.$axios.get(buildQueryUrl('/api/recharge', {
    currUserAccount: pinia.account,
    currToken: pinia.token,
    current: memberSearch.value.current,
    pageSize: memberSearch.value.pageSize,
    account: memberSearch.value.account,
    cardId: memberSearch.value.cardId,
    beginTime: memberSearch.value.beginTime,
    endTime: memberSearch.value.endTime,
  }))
    .then((res:any) => {
      if(res.status == 200){
        if(bool) message.success('查询成功');
        dataSources.value = res.data.records;
        memberSearch.value.current = res.data.current;
        memberSearch.value.pageSize = res.data.size;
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

function revoke(id:string){
  proxy?.$axios.post(buildQueryUrl('/api/recharge/revoke', {
    currUserAccount: pinia.account,
    currToken: pinia.token,
    id,
  }))
    .then((res:any) => {
      if(res.data === true){
        message.success('撤销成功');
      }else {
        message.error('撤销失败：该记录可能已被撤销')
      }
      search(false);
    }).catch(function (error:any) {
      if(error.response.status == 500){
        message.warn('身份信息已过期');
        pinia.account = '';
        pinia.user = '';
        pinia.token = '';
        proxy?.$router.push('/')
      }else{
        message.error('撤销失败，请稍后重试')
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
    :model="memberSearch"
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
      <a-input v-model:value="memberSearch.account" />
    </a-form-item>

    <a-form-item
      label="医保卡"
      name="cardId"
    >
      <a-input v-model:value="memberSearch.cardId" />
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
    <template #bodyCell="{ column ,record}">
      <template v-if="column.dataIndex === 'operation'">
        <a-popconfirm
          title="确定撤销吗？"
          ok-text="确定"
          cancel-text="取消"
          @confirm="revoke(record.id)"
        >
        <a-button type="link">撤销</a-button>
        </a-popconfirm>
      </template>
    </template>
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
