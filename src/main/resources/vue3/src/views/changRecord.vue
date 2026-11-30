<script setup lang="ts">
import { getCurrentInstance, Ref, ref } from 'vue';
import { message, TableProps } from 'ant-design-vue';
import { useUserStore } from '../store';
import { buildQueryUrl } from '../utils/query';
const pinia = useUserStore();

interface RecordSearch{
  beginTime:string,
  endTime:string,
  current: number,
  pageSize: number,
}

interface RecordInfo{
  id:number,
  recordTime:string,
  recordTimeBin:number,
  operator:string,
}

const instance = getCurrentInstance();

const proxy = instance?.appContext.config.globalProperties;

const recordSearch:Ref<RecordSearch> = ref<RecordSearch>({
  beginTime:'',
  endTime:'',
  current: 1,
  pageSize: 10,
})

const dataSources= ref<Array<RecordInfo>>([])

const columns = [
  {
    title: '调价时间',
    dataIndex: 'recordTime',
    align:'center',
    width:'40%'
  },
  {
    title: '操作人',
    dataIndex: 'operator',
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
    recordSearch.value.current = _pag.current;
    recordSearch.value.pageSize = _pag.pageSize;

    search(false);
}

const changeTime = (_value:any, dateString:any) => {
    recordSearch.value.beginTime = dateString[0];
    recordSearch.value.endTime = dateString[1];
}

function search(bool:boolean){
 if(bool)
 recordSearch.value.current = 1;

 proxy?.$axios.get(buildQueryUrl('/api/change-record', {
    currUserAccount: pinia.account,
    currToken: pinia.token,
    current: recordSearch.value.current,
    pageSize: recordSearch.value.pageSize,
    beginTime: recordSearch.value.beginTime,
    endTime: recordSearch.value.endTime,
  }))
    .then((res:any) => {
      if(res.status == 200){
        if(bool) message.success('查询成功');
        dataSources.value = res.data.records;
        recordSearch.value.current = res.data.current;
        recordSearch.value.pageSize = res.data.size;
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

function deleteI(id:string){
  proxy?.$axios.delete(buildQueryUrl('/api/change-record', {
    currUserAccount: pinia.account,
    currToken: pinia.token,
    id,
  }))
    .then((res:any) => {
      if(res.status == 200){
        message.success('删除成功');
        search(false);
      }else {
        message.error('删除失败')
        search(false);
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
  proxy?.$axios.put(buildQueryUrl('/api/change-record', {
    currUserAccount: pinia.account,
    currToken: pinia.token,
  }))
    .then((res:any) => {
      if(res.status == 200){
        message.success('新增成功');
        search(false);
      }else {
        message.error('新增失败')
        search(false);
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
    :model="recordSearch"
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

    <a-form-item>
      <a-button type="primary" @click="search(true)">查询</a-button>
      <a-popconfirm
          title="确定新增吗？"
          ok-text="确定"
          cancel-text="取消"
          @confirm="add()"
        >
        <a-button type="primary" style="margin-left: 10px;">新增</a-button>
        </a-popconfirm>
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
          title="确定删除吗？"
          ok-text="确定"
          cancel-text="取消"
          @confirm="deleteI(record.id)"
        >
        <a-button type="link">删除</a-button>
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
