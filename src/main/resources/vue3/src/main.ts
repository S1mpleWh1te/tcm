import { createApp } from 'vue'

import App from './App.vue'
import Antd from 'ant-design-vue'
import axios from 'axios';
import pinia from './store/index'
import router from './router/index'

import './style.css'
import 'ant-design-vue/dist/reset.css'

const app = createApp(App);

app.config.globalProperties.$axios = axios;
app.config.globalProperties.$router = router;

app.use(Antd)
app.use(pinia)
app.use(router)
app.use(axios)

app.mount('#app')
