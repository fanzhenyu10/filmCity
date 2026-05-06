<template>
  <div class="point-mall">
    <!-- 头部 -->
    <div class="header">
      <h1 class="title">积分商城</h1>
      <div class="point-card">
        <p class="point-label">我的积分</p>
        <span class="point-value">{{ data.point }}</span>
        <div class="point-icon">💰</div>
      </div>
    </div>
<!-- 优惠卷兑换规则 -->
<div class="rules-section">
  <h2 class="section-title">积分规则说明</h2>
  <div class="rules-content">
    <div class="rule-item">
      <span class="rule-icon">🎬</span>
      <div>
        <p class="rule-title">消费获积分</p>
        <p class="rule-desc">消费1元 = 1积分，仅限已取票的订单</p>
      </div>
    </div>
    <div class="rule-item">
      <span class="rule-icon">⏰</span>
      <div>
        <p class="rule-title">积分发放时间</p>
        <p class="rule-desc">订单取票后立即发放积分到账户</p>
      </div>
    </div>
    <div class="rule-item">
      <span class="rule-icon">🚫</span>
      <div>
        <p class="rule-title">退票规则</p>
        <p class="rule-desc">退票时已使用的积分不会退回</p>
      </div>
    </div>
    <div class="rule-item">
      <span class="rule-icon">🎫</span>
      <div>
        <p class="rule-title">优惠券规则</p>
        <p class="rule-desc">优惠券一旦兑换，积分不可退还</p>
      </div>
    </div>
  </div>
</div>
    <!-- 优惠券列表 -->
    <div class="coupon-section">
      <h2 class="section-title">积分兑换优惠券</h2>
      
      <div class="coupon-list" v-if="data.coupons.length > 0">
        <div class="coupon-item" v-for="item in data.coupons" :key="item.id">
          <!-- 左侧金额 -->
          <div class="coupon-amount">
            <span class="amount-text">{{ item.discountAmount }}元</span>
            <span class="amount-label">优惠券</span>
          </div>
          
          <!-- 中间信息 -->
          <div class="coupon-info">
            <h3 class="coupon-name">{{ item.name }}</h3>
            <p class="coupon-condition">满{{ item.minAmount }}元减{{ item.discountAmount }}元</p>
            <p class="coupon-points">所需积分：<span class="points-value">{{ item.points }}</span></p>
            <p class="coupon-expire">有效期：{{ item.expireDays }}天</p>
          </div>
          
          <!-- 右侧按钮 -->
          <div class="coupon-action">
            <button 
              class="exchange-btn"
              @click="handleExchange(item)"
              :disabled="data.point < item.points"
            >
              立即兑换
            </button>
          </div>
        </div>
      </div>
      
      <div class="empty-state" v-else>
        <p class="empty-text">暂无优惠券</p>
        <p class="empty-hint">敬请期待更多优惠活动</p>
      </div>
    </div>
  </div>
</template>

<script setup>
import request from '@/utils/request';
import { ElMessage } from 'element-plus';
import { reactive } from 'vue';

const data=reactive({
  user: JSON.parse(localStorage.getItem('xm-user')||'{}'),
  point:0,
  coupons:[],
})

const loadPoint = () =>{
request.get('/user/selectById/' + data.user.id).then(res => {
  if(res.code === '200'){
     data.point=res.data.point
  }else{
       ElMessage.error(res.msg)
       } 
   })
}

const loadCoupons = () => {
  request.get('/coupon/selectAll').then(res => {
    if (res.code === '200') {
      data.coupons = res.data
    } else {
      ElMessage.error(res.msg)
    }
  })
}

// 最简单的兑换方法
const handleExchange = (item) => { ElMessageBox.confirm('优惠卷一旦兑换积分不可返还', '优惠卷兑换确认', { type: 'warning' }).then(res => {
  console.log('用户ID:', data.user.id)
  console.log('优惠券ID:', item.id)
  // 调用兑换接口
  // request.post('/userCoupon/exchange', {
  //   params: {
  //     userId: data.user.id,
  //     couponId: item.id
  //   }
  // })//只对get方法有用
    request.post(`/userCoupon/exchange?userId=${data.user.id}&couponId=${item.id}`)
  .then(res => {
    if (res.code === '200') {
      ElMessage.success('兑换成功！')
      // 可以重新加载数据
      loadPoint()
      loadCoupons()
    } else {
      ElMessage.error(res.msg || '兑换失败')
    }
  })
})
}

loadCoupons()
loadPoint()

</script>


<style scoped>
.point-mall {
  padding: 20px;
  max-width: 1200px;
  margin: 0 auto;
}

/* 头部样式 */
.header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 40px;
  padding: 20px;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  border-radius: 12px;
  color: white;
}

.title {
  font-size: 32px;
  font-weight: bold;
  margin: 0;
  text-shadow: 0 2px 4px rgba(0,0,0,0.2);
}

.point-card {
  background: rgba(255, 255, 255, 0.2);
  backdrop-filter: blur(10px);
  padding: 20px 30px;
  border-radius: 10px;
  text-align: center;
  min-width: 150px;
  position: relative;
  border: 1px solid rgba(255, 255, 255, 0.3);
}

.point-label {
  font-size: 14px;
  opacity: 0.9;
  margin: 0 0 8px 0;
}

.point-value {
  font-size: 36px;
  font-weight: bold;
  display: block;
}

.point-icon {
  position: absolute;
  top: 10px;
  right: 10px;
  font-size: 24px;
}

/* 优惠券区域 */
.coupon-section {
  background: white;
  border-radius: 12px;
  padding: 30px;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.08);
}

.section-title {
  font-size: 24px;
  color: #333;
  margin-bottom: 30px;
  padding-bottom: 15px;
  border-bottom: 2px solid #f0f0f0;
}

/* 优惠券列表 */
.coupon-list {
  height: 400px;
  overflow-y: auto;
  border: 1px solid #e8e8e8;
  border-radius: 8px;
  padding: 16px;
}

.coupon-item {
  display: flex;
  align-items: center;
  background: white;
  border-radius: 10px;
  padding: 20px;
  border: 1px solid #e0e0e0;
  transition: all 0.3s ease;
  position: relative;
  overflow: hidden;
}

.coupon-item:hover {
  transform: translateY(-2px);
  box-shadow: 0 6px 20px rgba(0, 0, 0, 0.1);
  border-color: #667eea;
}

.coupon-item::before {
  content: '';
  position: absolute;
  left: 0;
  top: 0;
  bottom: 0;
  width: 4px;
  background: linear-gradient(to bottom, #667eea, #764ba2);
}

/* 左侧金额区域 */
.coupon-amount {
  flex-shrink: 0;
  width: 120px;
  text-align: center;
  padding-right: 20px;
  border-right: 2px dashed #e0e0e0;
}

.amount-text {
  display: block;
  font-size: 32px;
  font-weight: bold;
  color: #ff0000;
  line-height: 1;
}

.amount-label {
  font-size: 14px;
  color: #666;
  margin-top: 5px;
  display: block;
}

/* 中间信息区域 */
.coupon-info {
  flex: 1;
  padding: 0 30px;
}

.coupon-name {
  font-size: 18px;
  color: #333;
  margin: 0 0 10px 0;
}

.coupon-condition {
  color: #666;
  margin: 5px 0;
  font-size: 14px;
}

.coupon-points {
  color: #ff6b6b;
  margin: 5px 0;
  font-size: 15px;
}

.points-value {
  font-weight: bold;
  font-size: 18px;
}

.coupon-expire {
  color: #888;
  margin: 5px 0;
  font-size: 14px;
}

/* 右侧按钮区域 */
.coupon-action {
  flex-shrink: 0;
  width: 120px;
}

.exchange-btn {
  width: 100%;
  padding: 12px 0;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: white;
  border: none;
  border-radius: 25px;
  font-size: 16px;
  font-weight: bold;
  cursor: pointer;
  transition: all 0.3s ease;
}

.exchange-btn:hover {
  transform: scale(1.05);
  box-shadow: 0 4px 15px rgba(102, 126, 234, 0.4);
}

.exchange-btn:disabled {
  background: #cccccc;
  cursor: not-allowed;
  transform: none;
  box-shadow: none;
  opacity: 0.6;
}

/* 空状态 */
.empty-state {
  text-align: center;
  padding: 60px 20px;
}

.empty-text {
  font-size: 20px;
  color: #999;
  margin-bottom: 10px;
}

.empty-hint {
  color: #ccc;
  font-size: 14px;
}

/* 响应式设计 */
@media (max-width: 768px) {
  .header {
    flex-direction: column;
    text-align: center;
    gap: 20px;
  }
  
  .coupon-item {
    flex-direction: column;
    text-align: center;
  }
  
  .coupon-amount {
    width: 100%;
    border-right: none;
    border-bottom: 2px dashed #e0e0e0;
    padding-right: 0;
    padding-bottom: 20px;
    margin-bottom: 20px;
  }
  
  .coupon-info {
    padding: 0;
    margin-bottom: 20px;
  }
  
  .coupon-action {
    width: 100%;
  }
  
  .coupon-item::before {
    top: 0;
    left: 0;
    right: 0;
    width: auto;
    height: 4px;
    background: linear-gradient(to right, #667eea, #764ba2);
  }
}



/* 规则说明区域样式 */
.rules-section {
  margin-bottom: 30px;
  background: white;
  border-radius: 12px;
  padding: 25px;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.08);
}

.rules-content {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(250px, 1fr));
  gap: 20px;
}

.rule-item {
  display: flex;
  align-items: flex-start;
  gap: 15px;
  padding: 15px;
  background: #f8f9fa;
  border-radius: 10px;
  border-left: 4px solid #667eea;
}

.rule-icon {
  font-size: 24px;
  flex-shrink: 0;
}

.rule-title {
  font-weight: bold;
  color: #333;
  margin: 0 0 5px 0;
  font-size: 16px;
}

.rule-desc {
  color: #666;
  margin: 0;
  font-size: 14px;
  line-height: 1.4;
}

</style>