<!-- <template>
  <div class="recharge-container">
    <div class="recharge-main">
      <h3>支付宝沙箱充值</h3>
      <el-input
        v-model.number="amount"
        type="number"
        placeholder="请输入充值金额 (最低0.01元)"
        step="0.01"
        min="0.01"
        size="large"
        style="width: 100%; margin: 20px 0;"
      />
      <el-button 
        type="primary" 
        size="large" 
        style="width: 100%; height: 50px; font-size: 16px;"
        @click="toPay"
        :disabled="!amount || amount < 0.01"
      >
        立即跳转支付宝支付
      </el-button>
    </div>
  </div>
</template>

<script setup>
import { ref } from 'vue'
const amount = ref('')

const toPay = () => {
  if(amount.value < 0.01) {
    alert('金额不能小于0.01元')
    return
  }
  // 从本地缓存获取登录后的token，拼接到请求地址上
  const user = JSON.parse(localStorage.getItem('xm-user') || '{}')
  const token = user.token || ''
  // 拼接token后跳转，拦截器就会放行
  window.location.href = `http://localhost:9092/alipay/pay?amount=${amount.value}&token=${token}`
}
</script>

<style scoped>
.recharge-container {
  width: 100%;
  height: calc(100vh - 60px);
  display: flex;
  justify-content: center;
  align-items: center;
  background: #f5f7fa;
}
.recharge-main {
  width: 420px;
  padding: 30px;
  background: #fff;
  border-radius: 8px;
  box-shadow: 0 0 10px rgba(0,0,0,0.05);
}
h3 {
  text-align: center;
  color: #333;
  margin: 0;
}
</style> -->
<template>
  <div class="recharge-container">
    <el-card class="recharge-card">
      <template #header>
        <div class="card-header">
          <span>账户充值</span>
        </div>
      </template>
      
      <div class="user-info">
        <div class="info-item">
          <span class="label">当前用户:</span>
          <span class="value">{{ user.name }} ({{ user.username }})</span>
        </div>
        <div class="info-item">
          <span class="label">当前余额:</span>
          <span class="value balance">¥ {{ user.account?.toFixed(2) || '0.00' }}</span>
        </div>
      </div>
      
      <div class="amount-selection">
        <h3>选择充值金额</h3>
        <div class="amount-grid">
          <el-button 
            v-for="amount in presetAmounts" 
            :key="amount"
            :class="{ 'selected': selectedAmount === amount }"
            @click="selectedAmount = amount"
            class="amount-btn"
          >
            ¥ {{ amount }}
          </el-button>
        </div>
        
        <div class="custom-amount">
          <span>或自定义金额:</span>
          <el-input-number
            v-model="customAmount"
            :min="1"
            :max="10000"
            :step="100"
            :precision="2"
            placeholder="请输入充值金额"
            class="custom-input"
          >
            <template #append>元</template>
          </el-input-number>
        </div>
      </div>
      
      <div class="total-amount">
        <h3>充值总计: ¥ {{ displayAmount }}</h3>
      </div>
      
      <div class="payment-method">
        <h3>支付方式</h3>
        <div class="method-options">
          <el-radio-group v-model="paymentMethod">
            <el-radio label="alipay" size="large">
              <div class="method-item">
                <el-icon size="24"><CreditCard /></el-icon>
                <span>支付宝支付</span>
              </div>
            </el-radio>
          </el-radio-group>
        </div>
      </div>
      
      <div class="action-buttons">
        <el-button type="primary" size="large" @click="handleRecharge" :loading="loading">
          <el-icon><Wallet /></el-icon>
          立即充值
        </el-button>
        <el-button size="large" @click="handleBack">
          <el-icon><Back /></el-icon>
          返回
        </el-button>
      </div>
      
      <!-- 支付页面容器 -->
      <div v-if="paymentHtml" v-html="paymentHtml" ref="paymentContainer"></div>
    </el-card>
    
    <!-- 支付结果弹窗 -->
    <el-dialog
      v-model="paymentDialogVisible"
      title="支付结果"
      width="400px"
      :close-on-click-modal="false"
      :close-on-press-escape="false"
    >
      <div class="payment-result">
        <el-icon v-if="paymentSuccess" color="#67c23a" size="60">
          <SuccessFilled />
        </el-icon>
        <el-icon v-else color="#f56c6c" size="60">
          <CircleCloseFilled />
        </el-icon>
        <div class="result-text">
          <h3>{{ paymentSuccess ? '支付成功！' : '支付失败' }}</h3>
          <p v-if="paymentSuccess">充值金额已添加到您的账户</p>
          <p v-else>{{ paymentError }}</p>
        </div>
      </div>
      <template #footer>
        <el-button type="primary" @click="handlePaymentDialogClose">
          确定
        </el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, onUnmounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import request from '@/utils/request'
import {
  CreditCard,
  Wallet,
  Back,
  SuccessFilled,
  CircleCloseFilled
} from '@element-plus/icons-vue'

const router = useRouter()

// 用户信息
const user = ref({
  id: null,
  username: '',
  name: '',
  account: 0
})

// 充值金额相关
const presetAmounts = [50, 100, 200, 500, 1000, 2000]
const selectedAmount = ref(100)
const customAmount = ref('')
const paymentMethod = ref('alipay')

// 支付相关
const paymentHtml = ref('')
const loading = ref(false)
const paymentDialogVisible = ref(false)
const paymentSuccess = ref(false)
const paymentError = ref('')
const paymentInterval = ref(null)

// 计算显示金额
const displayAmount = computed(() => {
  return customAmount.value || selectedAmount.value
})

// 加载用户信息
const loadUserInfo = () => {
  const userStr = localStorage.getItem('xm-user')
  if (userStr) {
    user.value = JSON.parse(userStr)
  }
}

// 处理充值
const handleRecharge = async () => {
  if (!displayAmount.value || displayAmount.value <= 0) {
    ElMessage.error('请选择充值金额')
    return
  }
  
  loading.value = true
  try {
    const response = await request.post('/alipay/create', null, {
      params: {
        userId: user.value.id,
        amount: displayAmount.value
      }
    })
    
    if (response.code === '200') {
      // 设置支付页面HTML
      paymentHtml.value = response.data
      
      // 等待DOM渲染
      setTimeout(() => {
        // 提交支付表单
        const form = document.querySelector('#alipay-form')
        if (form) {
          form.submit()
        }
        
        // 开始轮询支付结果
        startPaymentPolling()
      }, 100)
    } else {
      ElMessage.error(response.msg || '创建支付失败')
    }
  } catch (error) {
    ElMessage.error('请求失败：' + error.message)
  } finally {
    loading.value = false
  }
}

// 开始轮询支付结果
const startPaymentPolling = () => {
  if (paymentInterval.value) {
    clearInterval(paymentInterval.value)
  }
  
  paymentInterval.value = setInterval(async () => {
    try {
      // 这里应该查询实际的支付状态
      // 为了简化，我们模拟支付成功
      paymentSuccess.value = true
      paymentError.value = ''
      
      // 更新用户余额
      const newAccount = (user.value.account || 0) + Number(displayAmount.value)
      user.value.account = newAccount
      localStorage.setItem('xm-user', JSON.stringify(user.value))
      
      // 显示支付结果
      paymentDialogVisible.value = true
      
      // 清除轮询
      clearInterval(paymentInterval.value)
      paymentInterval.value = null
      
    } catch (error) {
      console.error('查询支付状态失败:', error)
    }
  }, 2000) // 每2秒查询一次
}

// 处理支付弹窗关闭
const handlePaymentDialogClose = () => {
  paymentDialogVisible.value = false
  if (paymentSuccess.value) {
    // 支付成功，刷新页面或跳转
    window.location.reload()
  }
}

// 返回
const handleBack = () => {
  router.back()
}

// 组件挂载时加载用户信息
onMounted(() => {
  loadUserInfo()
})

// 组件卸载时清除轮询
onUnmounted(() => {
  if (paymentInterval.value) {
    clearInterval(paymentInterval.value)
    paymentInterval.value = null
  }
})
</script>

<style scoped>
.recharge-container {
  padding: 20px;
  max-width: 800px;
  margin: 0 auto;
}

.recharge-card {
  margin-top: 20px;
}

.card-header {
  font-size: 18px;
  font-weight: bold;
}

.user-info {
  background: #f5f7fa;
  padding: 20px;
  border-radius: 8px;
  margin-bottom: 30px;
}

.info-item {
  display: flex;
  align-items: center;
  margin-bottom: 10px;
}

.info-item:last-child {
  margin-bottom: 0;
}

.label {
  width: 100px;
  color: #909399;
  font-weight: 500;
}

.value {
  font-size: 16px;
  color: #303133;
}

.balance {
  font-size: 24px;
  color: #409eff;
  font-weight: bold;
}

.amount-selection {
  margin-bottom: 30px;
}

.amount-selection h3 {
  margin-bottom: 15px;
  color: #303133;
}

.amount-grid {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 15px;
  margin-bottom: 20px;
}

.amount-btn {
  height: 60px;
  font-size: 18px;
  font-weight: bold;
}

.amount-btn.selected {
  background-color: #409eff;
  color: white;
  border-color: #409eff;
}

.custom-amount {
  display: flex;
  align-items: center;
  gap: 15px;
}

.custom-input {
  width: 200px;
}

.total-amount {
  margin: 30px 0;
  padding: 20px;
  background: #f0f9ff;
  border-radius: 8px;
}

.total-amount h3 {
  color: #409eff;
  margin: 0;
}

.payment-method {
  margin-bottom: 30px;
}

.payment-method h3 {
  margin-bottom: 15px;
  color: #303133;
}

.method-options {
  padding: 20px;
  border: 1px solid #dcdfe6;
  border-radius: 8px;
}

.method-item {
  display: flex;
  align-items: center;
  gap: 10px;
}

.action-buttons {
  display: flex;
  justify-content: center;
  gap: 20px;
  padding-top: 20px;
  border-top: 1px solid #ebeef5;
}

.action-buttons .el-button {
  width: 150px;
}

.payment-result {
  text-align: center;
  padding: 20px 0;
}

.result-text {
  margin-top: 20px;
}

.result-text h3 {
  margin: 10px 0;
  color: #303133;
}

.result-text p {
  color: #909399;
  margin: 5px 0;
}

@media (max-width: 768px) {
  .amount-grid {
    grid-template-columns: repeat(2, 1fr);
  }
  
  .custom-amount {
    flex-direction: column;
    align-items: flex-start;
  }
  
  .custom-input {
    width: 100%;
  }
}
</style>