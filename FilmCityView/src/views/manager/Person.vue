<template>
  <div style="width: 50%" class="card-div">
    <el-form ref="user" :model="data.user" label-width="70px" style="padding: 20px" calss="el-form-item">
      <el-form-item prop="avatar" label="头像">
        <el-upload
            :action="baseUrl + '/files/upload'"
            :on-success="handleFileUpload"
            :filmShow-file-list="false"
            class="avatar-uploader"
        >
          <img v-if="data.user.avatar" :src="data.user.avatar" class="avatar" />
          <el-icon v-else class="avatar-uploader-icon"><Plus /></el-icon>
        </el-upload>
      </el-form-item>
      <el-form-item prop="username" label="用户名">
        <el-input disabled v-model="data.user.username" placeholder="请输入用户名"></el-input>
      </el-form-item>
      <el-form-item prop="name" label="名称">
        <el-input v-model="data.user.name" placeholder="请输入名称"></el-input>
      </el-form-item>
      <el-form-item prop="phone" label="电话">
        <el-input v-model="data.user.phone" placeholder="请输入电话"></el-input>
      </el-form-item>
      <el-form-item prop="email" label="邮箱">
        <el-input v-model="data.user.email" placeholder="请输入邮箱"></el-input>
      </el-form-item>
      <div style="text-align: center">
        <el-button type="primary" @click="update">保 存</el-button>
      </div>
    </el-form>
  </div>
</template>

<script setup>
import { reactive } from "vue";
import request from "@/utils/request.js";
import {ElMessage} from "element-plus";

const baseUrl = import.meta.env.VITE_BASE_URL

const data = reactive({
  user: JSON.parse(localStorage.getItem('xm-user') || '{}')
})

const handleFileUpload = (res) => {
  data.user.avatar = res.data
}

const emit = defineEmits(['updateUser'])
const update = () => {
  let url = (data.user.role === 'ADMIN' ? '/admin/update' : '/cinema/update')
  request.put(url, data.user).then(res => {
    if (res.code === '200') {
      ElMessage.success('保存成功')
      localStorage.setItem('xm-user', JSON.stringify(data.user))
      emit('updateUser')
    } else {
      ElMessage.error(res.msg)
    }
  })
}
</script>

<!-- <style>
.avatar-uploader {
  height: 120px;
}
.avatar-uploader .avatar {
  width: 120px;
  height: 120px;
  display: block;
}
.avatar-uploader .el-upload {
  border: 1px dashed var(--el-border-color);
  border-radius: 6px;
  cursor: pointer;
  position: relative;
  overflow: hidden;
  transition: var(--el-transition-duration-fast);
}

.avatar-uploader .el-upload:hover {
  border-color: var(--el-color-primary);
}

.el-icon.avatar-uploader-icon {
  font-size: 28px;
  color: #8c939d;
  width: 120px;
  height: 120px;
  text-align: center;
}
</style> -->
<style >
  /* 卡片 */
.card-div {
  background: white;
  border-radius: 12px;
  padding: 24px;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.08);
  transition: transform 0.3s ease, box-shadow 0.3s ease;
}

.card-div:hover {
  transform: translateY(-4px);
  box-shadow: 0 12px 24px rgba(0, 0, 0, 0.12);
}

/* 容器和图片上传 */
  .custom-container {
  background: #ffffff;
  border: 1px solid #e5e7eb;
  border-radius: 8px;
  padding: 24px;
  box-shadow: 0 1px 3px rgba(0, 0, 0, 0.05);
  transition: all 0.3s ease;
}

.custom-container:hover {
  box-shadow: 0 4px 6px rgba(0, 0, 0, 0.07);
  border-color: #d1d5db;
}
.avatar-uploader {
  height: 130px;
  width: 130px;
  margin: 0 auto;
}

.avatar-uploader .avatar {
  width: 100%;
  height: 100%;
  display: block;
  object-fit: cover;
  border-radius: 8px;
  border: 1px solid #e5e7eb;
  transition: all 0.2s ease;
}

.avatar-uploader .el-upload {
  width: 100%;
  height: 100%;
  border: 1px solid #e5e7eb;
  border-radius: 8px;
  cursor: pointer;
  position: relative;
  overflow: hidden;
  transition: all 0.2s ease;
  background: #ffffff;
  display: flex;
  align-items: center;
  justify-content: center;
}

.avatar-uploader .el-upload:hover {
  border-color: #4f46e5;
  background: #f9fafb;
}

.el-icon.avatar-uploader-icon {
  font-size: 24px;
  color: #6b7280;
  transition: color 0.2s ease;
}

.el-upload:hover .el-icon.avatar-uploader-icon {
  color: #4f46e5;
}

/* 加号图标 */
.avatar-uploader .el-upload::before {
  content: '+';
  position: absolute;
  top: 50%;
  left: 50%;
  transform: translate(-50%, -50%);
  font-size: 24px;
  color: #9ca3af;
  font-weight: 300;
}

.avatar-uploader .el-upload:hover::before {
  color: #4f46e5;
}


/* 表单 */
.el-form-item {
  margin-bottom: 24px;
}

.el-form-item__label {
  font-size: 14px;
  font-weight: 600;
  color: #374151;
  padding-bottom: 6px;
}

.el-form-item__content {
  position: relative;
}

.el-form-item--feedback .el-form-item__error {
  font-size: 12px;
  padding-top: 4px;
  color: #ef4444;
}

/* 悬停效果 */
.el-form-item:hover .el-form-item__label {
  color: #3b82f6;
}

/* 聚焦状态 */
.el-form-item.is-focused .el-form-item__label {
  color: #3b82f6;
}

/* 验证失败状态 */
.el-form-item.is-error .el-form-item__label {
  color: #ef4444;
}

/* 验证成功状态 */
.el-form-item.is-success .el-form-item__label {
  color: #10b981;
}

/* 响应式调整 */
@media (max-width: 768px) {
  .el-form-item {
    margin-bottom: 20px;
  }
  
  .el-form-item__label {
    font-size: 13px;
  }
}
</style>