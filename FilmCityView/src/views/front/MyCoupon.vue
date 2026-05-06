<template>
<div class="my-coupon-container">
  <h2 class="title">我的优惠券</h2>
=
  <div v-if="data.mycoupons.length > 0" class="coupon-list">
    <div class="coupon-item" v-for="item in data.mycoupons" :key="item.id">
      <!-- 优惠券左侧标签 -->
      <div class="coupon-tag">
        <span class="tag-text">优惠券</span>
      </div>
      
      <!-- 优惠券内容 -->
      <div class="coupon-content">
        <h3 class="coupon-name">{{ item.couponName }}</h3>
        <div class="coupon-info">
          <p class="info-item">
            <span class="icon">📅</span>
            <span>获得时间：{{ item.getTime }}</span>
          </p>
          <p class="info-item">
            <span class="icon">⏰</span>
            <span>有效期：{{ item.expireTime }}天</span>
          </p>
        </div>
      </div>
    </div>
</div>

  
  <div v-else class="empty-state">
    <div class="empty-icon">🎫</div>
    <p class="empty-text">暂无优惠券</p>
    <p class="empty-tip">敬请期待更多优惠活动</p>
  </div>
</div>

</template>



<script setup>
import request from '@/utils/request';
import { ElMessage } from 'element-plus';
import { reactive } from 'vue';


const data = reactive({
  user: JSON.parse(localStorage.getItem('xm-user') || '{}'),
  mycoupons:[]
})


const loadMyCoupons = () => {
    console.log('当前用户ID:', data.user.id);
  request.get('/userCoupon/selectAll', {
    params: {
     userId: data.user.id
    }
  }).then(res => {
    if (res.code === '200') {
      data.mycoupons = res.data
    } else {
      ElMessage.error(res.msg)
    }
  })
}
loadMyCoupons()
</script>

<style scoped>
.my-coupon-container {
  max-width: 800px;
  margin: 0 auto;
  padding: 24px;
  background: linear-gradient(135deg, #f5f7fa 0%, #c3cfe2 100%);
  min-height: 100vh;
}

.title {
  text-align: center;
  color: #2c3e50;
  margin-bottom: 32px;
  font-size: 28px;
  font-weight: 600;
  text-shadow: 1px 1px 2px rgba(0,0,0,0.1);
}

.coupon-list {
  /* display: flex; */
  /* flex-direction: column; */
  /* gap: 20px; */

  height: 500px;
  overflow-y: auto;
  border: 1px solid #e8e8e8;
  border-radius: 8px;
  padding: 16px;
}

.coupon-item {
  display: flex;
  background: white;
  border-radius: 16px;
  overflow: hidden;
  box-shadow: 0 6px 16px rgba(0, 0, 0, 0.1);
  transition: all 0.3s ease;
  position: relative;
}

.coupon-item:hover {
  transform: translateY(-4px);
  box-shadow: 0 12px 24px rgba(0, 0, 0, 0.15);
}

.coupon-item::before {
  content: "";
  position: absolute;
  right: 0;
  top: 0;
  bottom: 0;
  width: 20px;
  background: repeating-linear-gradient(
    90deg,
    transparent,
    transparent 5px,
    #f0f0f0 5px,
    #f0f0f0 10px
  );
  z-index: 1;
}

.coupon-tag {
  background: linear-gradient(135deg, #ff6b6b 0%, #ff8e53 100%);
  width: 100px;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 0 16px;
  position: relative;
  overflow: hidden;
}

.coupon-tag::after {
  content: "";
  position: absolute;
  right: -10px;
  top: 50%;
  transform: translateY(-50%);
  width: 20px;
  height: 20px;
  background: white;
  border-radius: 50%;
}

.tag-text {
  color: white;
  font-weight: bold;
  font-size: 18px;
  writing-mode: vertical-lr;
  letter-spacing: 6px;
  text-shadow: 1px 1px 2px rgba(0,0,0,0.2);
}

.coupon-content {
  flex: 1;
  padding: 24px;
  position: relative;
}

.coupon-name {
  color: #2c3e50;
  margin-bottom: 16px;
  font-size: 20px;
  font-weight: 600;
  border-bottom: 2px dashed #e0e0e0;
  padding-bottom: 12px;
}

.coupon-info {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.info-item {
  display: flex;
  align-items: center;
  gap: 10px;
  color: #666;
  font-size: 14px;
}

.info-item .icon {
  font-size: 16px;
}

/* 空状态样式 */
.empty-state {
  text-align: center;
  padding: 60px 20px;
  background: white;
  border-radius: 16px;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
}

.empty-icon {
  font-size: 64px;
  margin-bottom: 20px;
  animation: float 3s ease-in-out infinite;
}

@keyframes float {
  0%, 100% { transform: translateY(0px); }
  50% { transform: translateY(-10px); }
}

.empty-text {
  font-size: 22px;
  color: #2c3e50;
  margin-bottom: 10px;
  font-weight: 500;
}

.empty-tip {
  color: #95a5a6;
  font-size: 16px;
}

/* 响应式设计 */
@media (max-width: 768px) {
  .my-coupon-container {
    padding: 16px;
  }
  
  .title {
    font-size: 24px;
    margin-bottom: 24px;
  }
  
  .coupon-item {
    flex-direction: column;
  }
  
  .coupon-tag {
    width: 100%;
    height: 60px;
    padding: 0;
  }
  
  .tag-text {
    writing-mode: horizontal-tb;
    letter-spacing: 4px;
  }
  
  .coupon-content {
    padding: 20px;
  }
  
  .coupon-item::before {
    width: 100%;
    height: 20px;
    top: auto;
    bottom: 0;
    background: repeating-linear-gradient(
      0deg,
      transparent,
      transparent 5px,
      #f0f0f0 5px,
      #f0f0f0 10px
    );
  }
}
</style>