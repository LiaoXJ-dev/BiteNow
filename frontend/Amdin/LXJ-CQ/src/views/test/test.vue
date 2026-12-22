<template>
  <!-- 图片卡片上传，菜品图片 -->
  <el-upload
    ref="uploadRef"
    v-model:file-list="fileList"
    action=""
    list-type="picture-card"
    :auto-upload="false"
    :before-upload="handleBeforeUpload"
    :on-change="handleFileChange"
  >
    <el-icon><Plus /></el-icon>
  </el-upload>
  <el-button @click="submitUpload">提交上传</el-button>
</template>

<script setup>
import { ref } from 'vue'
import { ElMessage } from 'element-plus'
import { Plus } from '@element-plus/icons-vue'
import axios from 'axios'
import request from '@/utils/request'

const uploadRef = ref(null)
const fileList = ref([])
const fileRaw = ref(null)

// 文件选中回调
const handleFileChange = (file) => {
  fileRaw.value = file.raw
}

// 校验：图片类型+大小
const handleBeforeUpload = (rawFile) => {
  const isImg = rawFile.type.startsWith('image/')
  const isLt2M = rawFile.size / 1024 / 1024 < 2
  if (!isImg) {
    ElMessage.error('只能上传图片')
    return false
  }
  if (!isLt2M) {
    ElMessage.error('图片不能超过2MB')
    return false
  }
  return true
}

// 手动提交上传
const submitUpload = async () => {
  if (!fileRaw.value) {
    ElMessage.warning('请先选择图片')
    return
  }
  const formData = new FormData()
  // 后端接收参数名是 file
  formData.append('file', fileRaw.value)

  try {
    const res = await request.post('/upload', formData, {
      // ❗不要手动设置Content-Type！axios会自动处理multipart
      headers: {
        // token认证带上，你的hmall项目要传登录token
        Authorization: 'Bearer ' + localStorage.getItem('token'),
      },
    })
    ElMessage.success('上传成功')
    console.log('图片地址', res.data)
    // res.data 返回图片url，存到菜品表单image字段
  } catch (err) {
    ElMessage.error('上传失败')
    console.error(err)
  }
}
</script>
