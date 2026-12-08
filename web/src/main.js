import { createApp } from 'vue'
import {
  ElButton,
  ElDialog,
  ElEmpty,
  ElForm,
  ElFormItem,
  ElIcon,
  ElInput,
  ElLoading,
  ElOption,
  ElRate,
  ElSegmented,
  ElSelect,
  ElTable,
  ElTableColumn,
  ElTag,
} from 'element-plus'
import 'element-plus/dist/index.css'
import './style.css'
import './image-enhancements.css'
import App from './App.vue'

const app = createApp(App)

for (const component of [
  ElButton,
  ElDialog,
  ElEmpty,
  ElForm,
  ElFormItem,
  ElIcon,
  ElInput,
  ElOption,
  ElRate,
  ElSegmented,
  ElSelect,
  ElTable,
  ElTableColumn,
  ElTag,
]) {
  app.use(component)
}

app.use(ElLoading)
app.mount('#app')
