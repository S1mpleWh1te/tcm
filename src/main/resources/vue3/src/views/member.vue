<script setup lang="ts">
import { getCurrentInstance, Ref, ref } from 'vue';
import { message, SelectProps, TableProps } from 'ant-design-vue';
import { DownOutlined } from '@ant-design/icons-vue';
import { useUserStore } from '../store';
import { buildQueryUrl } from '../utils/query';
const pinia = useUserStore();

interface MemberSearch{
  account: string,
  cardId: string,
  name:string,
  current: number,
  pageSize: number,
  asc:boolean
}

interface ConsumeRecordSearch{
  account:string,
  current:number,
  pageSize:number,
}

interface MemberInfo{
  id:number,
  account:string,
  name:string,
  balance:string
  cardId:string
}

interface MemberAddInfo{
  account:string,
  name:string,
  balance:string
  cardId:string
}

interface MemberConsumeInfo{
  id:number,
  name:string,
  memberAccount:string,
  cardId:string,
  consumePrice:string
  beforeBalance:string,
  afterBalance:string,
  recordTime:string,
  recordTimeBin:number,
  operator:string,
  detail:string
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

interface ChangeRecordInfo{
  id:number,
  recordTime:string,
  recordTimeBin:number,
  operator:string,
}

const instance = getCurrentInstance();

const proxy = instance?.appContext.config.globalProperties;

const memberSearch:Ref<MemberSearch> = ref<MemberSearch>({
  account: '',
  name:'',
  cardId: '',
  current: 1,
  pageSize: 10,
  asc:true
})

const consumeRecordSearch:Ref<ConsumeRecordSearch> = ref<ConsumeRecordSearch>({
  account:'',
  current: 1,
  pageSize: 10,
})

const rechargeRecordSearch:Ref<ConsumeRecordSearch> = ref<ConsumeRecordSearch>({
  account:'',
  current: 1,
  pageSize: 10,
})

const dataSources= ref<Array<MemberInfo>>([])

const consumeDataSources= ref<Array<MemberConsumeInfo>>([])

const rechargeDataSources= ref<Array<MemberRechargeInfo>>([])

const addForm = ref<MemberAddInfo>({
  account:'',
  name:'',
  balance:'',
  cardId:''
})

const changeRecordInfo = ref<ChangeRecordInfo>();

const selectPrograms = ref([]);

const options = ref<SelectProps['options']>([]);

const consumeAccount = ref<string>('')

const consumeVisible = ref<boolean>(false);

const rechargeAccount = ref<string>('')

const rechargeVisible = ref<boolean>(false);

const rechargePrice = ref<string>('')

const editVisible = ref<boolean>(false);

const consumeRecordVisible = ref<boolean>(false);

const consumeRecordAccount = ref<string>('');

const rechargeRecordVisible = ref<boolean>(false);

const rechargeRecordAccount = ref<string>('');

const consumeDetailInfos = ref<any>();

const consumeDetailVisible = ref<boolean>(false)

const editForm = ref<MemberAddInfo>({
  account:'',
  name:'',
  balance:'',
  cardId:''
})

const columns = [
  {
    title: '账号',
    dataIndex: 'account',
    align:'center',
    width:'12%'
  },
  {
    title: '会员名称',
    dataIndex: 'name',
    align:'center',
    width:'8%'
  },
  {
    title: '余额',
    dataIndex: 'balance',
    align:'center',
    sorter: true,
    width:'8%'
  },
  {
    title: '医保卡号',
    dataIndex: 'cardId',
    align:'center',
    width:'10%'
  },
  {
    title: '修改时间',
    dataIndex: 'mtime',
    align:'center',
    width:'14%'
  },
  {
    title: '最后消费时间',
    dataIndex: 'consumeTime',
    align:'center',
    width:'14%'
  },
  {
    title: '最后充值时间',
    dataIndex: 'rechargeTime',
    align:'center',
    width:'14%'
  },
  {
    title:'操作',
    dataIndex:'operation',
    align:'center',
    width:'22%'
  }
];

const consumeColumns = [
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
    width:'15%'
  },
  {
    title: '医保卡号',
    dataIndex: 'cardId',
    align:'center',
    width:'15%'
  },
  {
    title: '消费金额',
    dataIndex: 'consumePrice',
    align:'center',
    width:'10%'
  },
  {
    title: '消费前余额',
    dataIndex: 'beforeBalance',
    align:'center',
    width:'10%'
  },
  {
    title: '消费后余额',
    dataIndex: 'afterBalance',
    align:'center',
    width:'10%'
  },
  {
    title: '消费时间',
    dataIndex: 'recordTime',
    align:'center',
    width:'15%'
  },
  {
    title: '操作人',
    dataIndex: 'operator',
    align:'center',
    width:'15%'
  },
  {
    title: '操作',
    dataIndex: 'operation',
    align:'center',
    width:'12%'
  }
];

const rechargeColumns = [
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
    width:'15%'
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
    width:'15%'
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
    width:'12%'
  }
]

const pagination = ref({
  total: 0,
  current: 1,
  pageSize: 10,
});

const consumePagination = ref({
  total: 0,
  current: 1,
  pageSize: 10,
});

const rechargePagination = ref({
  total: 0,
  current: 1,
  pageSize: 10,
})

const addVisible = ref<boolean>(false);

const tableChange: TableProps['onChange'] = 
  (
    _pag:any,
    _filters: any,
    _sorter: any,
  ) => {
    memberSearch.value.current = _pag.current;
    memberSearch.value.pageSize = _pag.pageSize;
    if(_sorter.order === "descend"){
      memberSearch.value.asc = false;
    }else{
      memberSearch.value.asc = true;
    }

    search(false);
}

const consumeTableChange: TableProps['onChange'] = 
  (
    _pag:any,
    _filters: any,
    _sorter: any,
  ) => {
    consumeRecordSearch.value.current = _pag.current;
    consumeRecordSearch.value.pageSize = _pag.pageSize;

    consumeSearch();
}

const rechargeTableChange: TableProps['onChange'] = 
  (
    _pag:any,
    _filters: any,
    _sorter: any,
  ) => {
    rechargeRecordSearch.value.current = _pag.current;
    rechargeRecordSearch.value.pageSize = _pag.pageSize;

    rechargeSearch();
}

const isAllowClick = ref(true);

function search(bool:boolean){
  if(bool)
  memberSearch.value.current = 1;
  proxy?.$axios.get(buildQueryUrl('/api/member', {
    currUserAccount: pinia.account,
    currToken: pinia.token,
    current: memberSearch.value.current,
    pageSize: memberSearch.value.pageSize,
    account: memberSearch.value.account,
    cardId: memberSearch.value.cardId,
    name: memberSearch.value.name,
    asc: memberSearch.value.asc,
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

function consumeSearch(){
  proxy?.$axios.get(buildQueryUrl('/api/consume/member', {
    currUserAccount: pinia.account,
    currToken: pinia.token,
    current: consumeRecordSearch.value.current,
    pageSize: consumeRecordSearch.value.pageSize,
    account: consumeRecordSearch.value.account,
  }))
    .then((res:any) => {
      if(res.status == 200){
        consumeDataSources.value = res.data.records;
        consumeRecordSearch.value.current = res.data.current;
        consumeRecordSearch.value.pageSize = res.data.size;
        consumePagination.value.total = res.data.total;
        consumePagination.value.current = res.data.current;
        consumePagination.value.pageSize = res.data.size;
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

function rechargeSearch(){
  proxy?.$axios.get(buildQueryUrl('/api/recharge/member', {
    currUserAccount: pinia.account,
    currToken: pinia.token,
    current: rechargeRecordSearch.value.current,
    pageSize: rechargeRecordSearch.value.pageSize,
    account: rechargeRecordSearch.value.account,
  }))
    .then((res:any) => {
      if(res.status == 200){
        rechargeDataSources.value = res.data.records;
        rechargeRecordSearch.value.current = res.data.current;
        rechargeRecordSearch.value.pageSize = res.data.size;
        rechargePagination.value.total = res.data.total;
        rechargePagination.value.current = res.data.current;
        rechargePagination.value.pageSize = res.data.size;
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
  const account = String(addForm.value.account || '').trim();
  const name = String(addForm.value.name || '').trim();
  const balanceText = String(addForm.value.balance ?? '').trim();
  if(!account || !name){
    message.warning('账号和名字不能为空');
    return;
  }
  if(balanceText !== '' && !/^-?\d+(\.\d{1,2})?$/.test(balanceText)){
    message.warning('金额必须是最多两位小数的数字（可为负数）');
    return;
  }
  proxy?.$axios.put(buildQueryUrl('/api/member', {
    currUserAccount: pinia.account,
    currToken: pinia.token,
  }), {
    account,
    name,
    balance: balanceText === '' ? 0 : Number(balanceText),
    cardId: String(addForm.value.cardId || '').trim() || null,
  })
    .then((res:any) => {
      if(res.data){
        message.success('新增成功');
        
        clearAddForm();
        search(false);
      }else {
        message.error('账号已存在')
      }
    }).catch(function (error:any) {
      if(error.response.status == 500){
        message.warn('身份信息已过期');
        pinia.account = '';
        pinia.user = '';
        pinia.token = '';
        proxy?.$router.push('/')
      }else{
        message.error(error?.response?.data?.msg || '新增失败，请检查输入')
      }
    });
}

function clearAddForm(){
  addForm.value.account = '';
  addForm.value.name = '';
  addForm.value.balance = '';
  addForm.value.cardId = '';
  addVisible.value = false;
}

function consume(){
  if(! isAllowClick.value){
    return;
  }
  if(!selectPrograms.value || selectPrograms.value.length === 0){
    message.warning('请至少选择一个诊疗项目');
    return;
  }
  isAllowClick.value = false;
  proxy?.$axios.post(buildQueryUrl('/api/member/consume', {
    currUserAccount: pinia.account,
    currToken: pinia.token,
  }), { account:consumeAccount.value, selectPrograms: selectPrograms.value })
    .then((res:any) => {
      if(res.data){
        message.success(consumeAccount.value + '消费成功');
        consumeAccount.value = '';
        consumeVisible.value = false;
        selectPrograms.value = [];
        search(false);
      }else {
        message.error(consumeAccount.value + '消费失败')
      }
    }).catch(function (error:any) {
      if(error.response.status == 500){
        message.warn('身份信息已过期');
        pinia.account = '';
        pinia.user = '';
        pinia.token = '';
        proxy?.$router.push('/')
      }else{
        message.error('消费失败，请稍后重试')
      }
    }).finally(function () {
      // 必须等请求结束再恢复按钮，否则双击会重复提交
      isAllowClick.value = true;
    });
}

function recharge(){
  if(! isAllowClick.value){
    return;
  }
  const amountText = String(rechargePrice.value).trim();
  if(!/^\d+(\.\d{1,2})?$/.test(amountText) || Number(amountText) <= 0){
    message.warning('请输入大于 0 且最多两位小数的充值金额');
    return;
  }
  const amount = Number(amountText);
  isAllowClick.value = false;
  proxy?.$axios.post(buildQueryUrl('/api/member/recharge', {
    currUserAccount: pinia.account,
    currToken: pinia.token,
  }), { account:rechargeAccount.value, rechargePrice: amount })
    .then((res:any) => {
      if(res.data){
        message.success(rechargeAccount.value + '充值成功');
        rechargeAccount.value = '';
        rechargePrice.value = '';
        rechargeVisible.value = false;
        search(false);
      }else {
        message.error(rechargeAccount.value + '充值失败')
      }
    }).catch(function (error:any) {
      if(error.response.status == 500){
        message.warn('身份信息已过期');
        pinia.account = '';
        pinia.user = '';
        pinia.token = '';
        proxy?.$router.push('/')
      }else{
        message.error('充值失败，请稍后重试')
      }
    }).finally(function () {
      isAllowClick.value = true;
    });
}

function openCosume(val:string){
  consumeVisible.value = true;
  consumeAccount.value = val;
}

function openRecharge(val:string){
  rechargeVisible.value = true;
  rechargeAccount.value = val;
}

function getPrograms(){
  proxy?.$axios.get(buildQueryUrl('/api/program-info', {
    currUserAccount: pinia.account,
    currToken: pinia.token,
  }))
    .then((res:any) => {
      if(res.status == 200){
        options.value = res.data.map((dt:any) => ({value:dt.programNo, label:(dt.programName+ '(' + dt.balance + ')')}))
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

function edit(record:MemberInfo){
  editForm.value.account = record.account;
  editForm.value.balance = record.balance;
  editForm.value.name = record.name;
  editForm.value.cardId = record.cardId;

  editVisible.value = true;
}

function editUpload(){
  const name = String(editForm.value.name || '').trim();
  const balanceText = String(editForm.value.balance ?? '').trim();
  if(!name){
    message.warning('名字不能为空');
    return;
  }
  if(balanceText !== '' && !/^-?\d+(\.\d{1,2})?$/.test(balanceText)){
    message.warning('金额必须是最多两位小数的数字（可为负数）');
    return;
  }
  proxy?.$axios.put(buildQueryUrl('/api/member/edit', {
    currUserAccount: pinia.account,
    currToken: pinia.token,
  }), {
    account: editForm.value.account,
    name,
    balance: balanceText === '' ? undefined : Number(balanceText),
    cardId: String(editForm.value.cardId || '').trim() || null,
  })
    .then((res:any) => {
      if(res.data){
        message.success('修改成功');
        
        clearEditForm();
        search(false);
      }else {
        message.error('修改失败')
      }
    }).catch(function (error:any) {
      if(error.response.status == 500){
        message.warn('身份信息已过期');
        pinia.account = '';
        pinia.user = '';
        pinia.token = '';
        proxy?.$router.push('/')
      }else{
        message.error(error?.response?.data?.msg || '修改失败，请检查输入')
      }
    });
}

function clearEditForm(){
  editForm.value.account = '';
  editForm.value.balance = '';
  editForm.value.name = '';
  editForm.value.cardId = '';

  editVisible.value = false;
}

function deleteInfo(record:MemberInfo){
  proxy?.$axios.delete(buildQueryUrl('/api/member', {
    currUserAccount: pinia.account,
    currToken: pinia.token,
    account: record.account,
  }))
    .then((res:any) => {
      if(res.data){
        message.success('删除成功');
        search(false)
      }else {
        message.error('删除失败')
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

function openConsumeRecord(val:string){
  consumeRecordAccount.value = val;

  consumeRecordSearch.value.account = val;
  consumeRecordSearch.value.current = 1;
  consumeRecordSearch.value.pageSize = 10;

  consumeSearch();
  consumeRecordVisible.value = true;
}

function openRechageRecord(val:string){
  rechargeRecordAccount.value = val;

  rechargeRecordSearch.value.account = val;
  rechargeRecordSearch.value.current = 1;
  rechargeRecordSearch.value.pageSize = 10;

  rechargeSearch();
  rechargeRecordVisible.value = true;
}

function revoke(id:string, type:'consume'|'recharge' = 'consume'){
  const url = type === 'consume' ? '/api/consume/revoke' : '/api/recharge/revoke';
  proxy?.$axios.post(buildQueryUrl(url, {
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
      if(type === 'consume') consumeSearch(); else rechargeSearch();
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

function detail(record:MemberConsumeInfo){
  try{
    consumeDetailInfos.value = record.detail ? JSON.parse(record.detail) : [];
  }catch{
    consumeDetailInfos.value = [];
    message.error('消费明细解析失败');
  }
  consumeRecordVisible.value = false;
  consumeDetailVisible.value = true;
}

getPrograms()

const bodyStyle =ref({
height:'400px',
overflowY:'auto',
overflowX:'hidden'
})

function searchChange(){
  proxy?.$axios.get(buildQueryUrl('/api/change-record/last', {
    currUserAccount: pinia.account,
    currToken: pinia.token,
  }))
    .then((res:any) => {
      if(res.status == 200){
        changeRecordInfo.value = res.data.records.length > 0 ? res.data.records[0] : null;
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
searchChange();

function clacClass(record:any, _index:any){
  var timestamp = new Date(record.rechargeTime).getTime();
  
  timestamp = timestamp / 1000;
    
  if(changeRecordInfo.value == null)  {
    return ''; 
  }
  if(timestamp < changeRecordInfo.value.recordTimeBin){
    return 'table-striped'; 
  }
}

// 进入页面时按默认查询条件自动查询
search(false);
</script>

<template>
<div class="publicHeader">
  <a-form
    :model="memberSearch"
    name="horizontal_member"
    layout="inline"
  >
    <a-form-item
      label="账号"
      name="account"
    >
      <a-input v-model:value="memberSearch.account" />
    </a-form-item>

    <a-form-item
      label="名称"
      name="account"
    >
      <a-input v-model:value="memberSearch.name" />
    </a-form-item>

    <a-form-item
      label="医保卡"
      name="cardId"
    >
      <a-input v-model:value="memberSearch.cardId" />
    </a-form-item>

    <a-form-item>
      <a-button type="primary" @click="search">查询</a-button>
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
    :pagination="pagination"
    :rowClassName="clacClass"
    @change="tableChange"
    
    bordered
    size="small"
    style="text-align: center;"
  >
    <template #bodyCell="{ column ,record}">
      <template v-if="column.dataIndex === 'operation'">
        <a-dropdown :trigger="['click']">
          <a-button type="link">
            操作记录
            <DownOutlined />
          </a-button>
          <template #overlay>
            <a-menu>
            <a-menu-item>
              <a-button type="link" @click="openConsumeRecord(record.account)">消费记录</a-button>
            </a-menu-item>
            <a-menu-item>
              <a-button type="link" @click="openRechageRecord(record.account)">充值记录</a-button>
            </a-menu-item>
          </a-menu>
          </template>
        </a-dropdown>
        
        <a-dropdown :trigger="['click']">
          <a-button type="link">
            会员操作
            <DownOutlined />
          </a-button>
          <template #overlay>
            <a-menu>
            <a-menu-item>
              <a-button type="link" @click="openCosume(record.account)">消费</a-button>
            </a-menu-item>
            <a-menu-item>
              <a-button type="link" @click="openRecharge(record.account)">充值</a-button>
            </a-menu-item>
            <a-menu-item>
              <a-button type="link" @click="edit(record)">修改</a-button>
            </a-menu-item>
          </a-menu>
          </template>
        </a-dropdown>
        <a-popconfirm
          title="确定删除吗？"
          ok-text="确定"
          cancel-text="取消"
          @confirm="deleteInfo(record)"
        >
        <a-button type="link">删除</a-button>
        </a-popconfirm>
      </template>
    </template>
  </a-table>

  <a-modal class="modal" :maskClosable="false" v-model:open="addVisible" title="新增会员信息" @ok="add" @cancel="clearAddForm">
    <a-form>
      <a-form-item label="账号">
        <a-input v-model:value="addForm.account"/>
      </a-form-item>

      <a-form-item label="名字">
        <a-input v-model:value="addForm.name"/>
      </a-form-item>

      <a-form-item label="金额">
        <a-input v-model:value="addForm.balance"/>
      </a-form-item>

      <a-form-item label="医保卡">
        <a-input v-model:value="addForm.cardId"/>
      </a-form-item>
    </a-form>
  </a-modal>

  <a-modal class="modal" v-model:open="editVisible" :maskClosable="false" :title="`修改会员信息(${editForm.name})`" @ok="editUpload" @cancel="clearEditForm">
    <a-form>
      <a-form-item label="账号">
        <a-input v-model:value="editForm.account" :disabled="true"/>
      </a-form-item>

      <a-form-item label="名字">
        <a-input v-model:value="editForm.name"/>
      </a-form-item>

      <a-form-item label="金额">
        <a-input v-model:value="editForm.balance"/>
      </a-form-item>

      <a-form-item label="医保卡">
        <a-input v-model:value="editForm.cardId"/>
      </a-form-item>
    </a-form>
  </a-modal>

  <a-modal class="modal" v-model:open="consumeVisible" :maskClosable="false" :title="'会员消费(' + consumeAccount + ')'" @ok="() => consume()" @cancel="() => {selectPrograms = [];consumeVisible = false}">
    <a-form>

      <a-form-item label="所作项目">
        <a-select
          v-model:value="selectPrograms"
          mode="multiple"
          style="width: 100%"
          :options="options"
        ></a-select>
      </a-form-item>

    </a-form>
  </a-modal>

  <a-modal class="modal" v-model:open="rechargeVisible" :maskClosable="false" :title="'会员充值(' + rechargeAccount + ')'"@ok="() => recharge()"  @cancel="() => {rechargePrice = '';rechargeVisible = false}">
    <a-form>

      <a-form-item label="金额">
        <a-input v-model:value="rechargePrice"/>
      </a-form-item>

    </a-form>
  </a-modal>

  <a-modal class="modal" style="width: 1200px;" v-model:open="consumeRecordVisible" :maskClosable="false" :title="'消费记录(' + consumeRecordAccount + ')'" :footer=null  @cancel="() => consumeRecordVisible = false">
    <a-table 
    :columns="consumeColumns"
    :data-source="consumeDataSources"
    :pagination="consumePagination"
    @change="consumeTableChange"
    :scroll="{ x: 'hidden', y: 400 }"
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
          @confirm="revoke(record.id, 'consume')"
        >
        <a-button type="link">撤销</a-button>
        </a-popconfirm>
        
        <a-button type="link" @click="detail(record)">详情</a-button>
      </template>
    </template>
  </a-table>
  </a-modal>

  <a-modal class="modal" :bodyStyle="bodyStyle" :maskClosable="false" v-model:open="consumeDetailVisible" title="详细信息" :footer = null @cancel="() => consumeDetailVisible = false">
    <a-form >
      <a-row :gutter="24" v-for="item in consumeDetailInfos">
        <a-col :span="12">
          <a-form-item label="项目名称">
            <a-input :disabled="true" v-model:value="item.programName"/>
          </a-form-item>
        </a-col>
        <a-col :span="12">
          <a-form-item label="金额">
            <a-input :disabled="true" v-model:value="item.balance"/>
          </a-form-item>
        </a-col>
      </a-row>
    </a-form>
  </a-modal>

  <a-modal class="modal" style="width: 1200px;" v-model:open="rechargeRecordVisible" :maskClosable="false" :title="'充值记录(' + rechargeRecordAccount + ')'" :footer=null  @cancel="() => rechargeRecordVisible = false">
    <a-table 
    :columns="rechargeColumns"
    :data-source="rechargeDataSources"
    :pagination="rechargePagination"
    @change="rechargeTableChange"
    :scroll="{ x: 'hidden', y: 400 }"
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
          @confirm="revoke(record.id, 'recharge')"
        >
        <a-button type="link">撤销</a-button>
        </a-popconfirm>
      </template>
    </template>
  </a-table>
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

<style>
.table-striped {   
    color: red;   
}
</style>
