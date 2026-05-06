<template>
  <div class="pay-page">
    <el-card>
      <template #header>
        <h2>支付宝支付</h2>
      </template>
      
      <el-form :model="form" :rules="rules" ref="formRef" label-width="100px">
        <el-form-item label="订单号" prop="orderNo">
          <el-input v-model="form.orderNo" placeholder="输入订单号" />
        </el-form-item>
        
        <el-form-item label="支付金额" prop="amount">
          <el-input-number 
            v-model="form.amount" 
            :min="0.01" 
            :step="0.01"
            placeholder="输入金额"
            style="width: 100%">
            <template #append>元</template>
          </el-input-number>
        </el-form-item>
        
        <el-form-item label="商品名称" prop="subject">
          <el-input v-model="form.subject" placeholder="输入商品名称" />
        </el-form-item>
        
        <el-form-item>
          <el-button type="primary" @click="submitPay" :loading="loading">
            去支付
          </el-button>
        </el-form-item>
      </el-form>
    </el-card>
    
    <!-- 支付宝表单容器 -->
    <div v-html="alipayForm" v-if="alipayForm" style="display: none;"></div>
  </div>
</template>

<script setup>
import { ref, reactive } from 'vue'
import axios from 'axios'

const formRef = ref()
const loading = ref(false)
const alipayForm = ref('')

const form = reactive({
  orderNo: 'ORDER' + Date.now(),
  amount: 0.01,
  subject: '测试商品'
})

const rules = {
  orderNo: [{ required: true, message: '请输入订单号', trigger: 'blur' }],
  amount: [{ required: true, message: '请输入金额', trigger: 'blur' }],
  subject: [{ required: true, message: '请输入商品名称', trigger: 'blur' }]
}

const submitPay = async () => {
  try {
    await formRef.value.validate()
    loading.value = true
    
    const response = await axios.post('/api/alipay/pay', {
      orderNo: form.orderNo,
      amount: form.amount.toString(),
      subject: form.subject
    })
    
    // 显示支付宝支付表单并自动提交
    alipayForm.value = response.data
    
    // 等待DOM渲染后找到并提交表单
    setTimeout(() => {
      const form = document.querySelector('form')
      if (form) {
        form.submit()
      } else {
        // 如果找不到form，新窗口打开HTML
        const newWindow = window.open()
        newWindow.document.write(response.data)
      }
    }, 100)
    
  } catch (error) {
    console.error('支付失败:', error)
    ElMessage.error('支付失败')
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
.pay-page {
  padding: 20px;
  max-width: 500px;
  margin: 0 auto;
}
</style>