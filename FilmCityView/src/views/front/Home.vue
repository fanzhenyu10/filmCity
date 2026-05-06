<template>

  <!-- disizu 跑马灯-->
 <div class="film-marquee-with-buttons">
    <!-- 左右按钮 -->
    <button class="nav-btn left-btn" @click="scrollLeft">‹</button>
    <button class="nav-btn right-btn" @click="scrollRight">›</button>
    
    <!-- 修改这里：移除固定高度，让内容决定高度 -->
    <div class="marquee-container" ref="marqueeRef">
      <div class="marquee-track" :style="{ transform: `translateX(${translateX}px)` }">
        <div 
          v-for="(film, index) in [...films, ...films]" 
          :key="`${film.id || index}-${index}`" 
          class="film-card"
        >
          <!-- 确保图片容器高度自适应 -->
          <div class="image-wrapper" style="cursor: pointer" @click="navTo('/front/filmDetail?id=' + film.id)">
            <img :src="film.img || ''" :alt="film.name" >
          </div>
          <div class="film-title">{{ film.name }}</div>
        </div>
      </div>
    </div>
  </div>


  <div style="width: 70%; margin: 20px auto; display: flex">
    <div style="flex: 1">
      <div style="display: flex; align-items: center">
        <div style="flex: 1; font-size: 22px; color: #ef4238">正在热播（{{ data.data1?.length }}部）</div>
        <div style="width: 80px; text-align: right; color: #ef4238; cursor: pointer" @click="$router.push('/front/film')">全部 ></div>
      </div>
      <div style="margin-top: 20px">
        <el-row :gutter="15">
          <el-col :span="6" v-for="item in data.playingData" style="margin-bottom: 20px">
            <img :src="item.img" alt="" style="width: 100%; height: 260px; border-top-left-radius: 5px; border-top-right-radius: 5px">
            <el-button type="primary" plain style="width: 100%; height: 35px" @click="navTo('/front/filmDetail?id=' + item.id)">购票</el-button>
          </el-col>
        </el-row>
      </div>
      <div style="flex: 1; margin-top: 20px">
        <div style="display: flex; align-items: center">
          <div style="flex: 1; font-size: 22px; color: #2d98f3">即将上映（{{ data.data2?.length }}部）</div>
          <div style="width: 80px; text-align: right; color: #2d98f3; cursor: pointer" @click="$router.push('/front/film')">全部 ></div>
        </div>
      </div>
      <div style="margin-top: 20px">
        <el-row :gutter="15">
          <el-col :span="6" v-for="item in data.noPlayData" style="margin-bottom: 20px; cursor: pointer" @click="navTo('/front/filmDetail?id=' + item.id)">
            <img :src="item.img" alt="" style="width: 100%; height: 260px; border-top-left-radius: 5px; border-top-right-radius: 5px">
            <div style="margin-top: 5px; font-size: 18px" class="line1">{{ item.title }}</div>
            <div style="margin-top: 5px; font-size: 16px; color: orange">{{ item.start }} 上映</div>
          </el-col>
        </el-row>
      </div>

      <div style="flex: 1; margin-top: 20px">
        <div style="display: flex; align-items: center">
          <div style="flex: 1; font-size: 22px; color: #2d98f3">影片推荐（{{ data.data3?.length }}部）</div>
          <div style="width: 80px; text-align: right; color: #2d98f3; cursor: pointer" @click="$router.push('/front/film')">全部 ></div>
        </div>
      </div>
      <div style="margin-top: 20px">
        <el-row :gutter="15">
          <el-col :span="6" v-for="item in data.recommendList" style="margin-bottom: 20px">
            <img :src="item.img" alt="" style="width: 100%; height: 260px; border-top-left-radius: 5px; border-top-right-radius: 5px">
            <el-button type="primary" plain style="width: 100%; height: 35px" @click="navTo('/front/filmDetail?id=' + item.id)">购票</el-button>
          </el-col>
        </el-row>
      </div>
    </div>


<!-- 右侧排行榜 -->
    <div style="width: 300px; margin-left: 50px">
      <div style="display: flex; align-items: center">
        <div style="flex: 1; font-size: 22px; color: #ef4238">总票房Top 10</div>
        <div style="width: 100px; text-align: right; color: #ef4238; cursor: pointer" @click="$router.push('/front/charts')">查看完整榜单 ></div>
      </div>
      <div style="margin-top: 20px; border: 1px solid #dddddd; padding: 20px; border-radius: 5px">
        <div style="display: flex; grid-gap: 20px; margin-bottom: 20px">
          <img :src="data.firstTotal.img" alt="" style="width: 80px; height: 80px">
          <div style="flex: 1; width: 0">
            <div style="font-size: 22px;cursor: pointer;" class="line1"@click="navTo('/front/filmDetail?id=' + data.firstTotal.id)">{{ data.firstTotal.title }}</div>
            <div style="margin-top: 10px; color: red; font-size: 18px; font-weight: bold">{{ (data.firstTotal.total * 1).toFixed(2) }}元</div>
          </div>
        </div>
        <div style="display: flex; grid-gap: 10px; margin-bottom: 20px" v-for="(item, index) in data.topTotal">
          <div style="width: 15px; font-size: 16px">{{ index + 2 }}</div>
          <div style="flex: 1; cursor: pointer; font-size: 16px" class="line1" @click="navTo('/front/filmDetail?id=' + item.id)">{{ item.title }}</div>
          <div style="width: 70px; text-align: right; color: red">{{ (item.total * 1).toFixed(2) }}元</div>
        </div>
      </div>

      <!-- <div style="margin-top: 50px; display: flex; grid-gap: 20px; align-items: center; background-color: #efefef">
        <div style="background-color: red; font-size: 18px; text-align: center; color: white; width: 40px; padding: 10px">今日票房</div>
        <div style="flex: 1">
          <div style="display: flex; color: red; align-items: center">
            <div style="flex: 1; font-size: 26px">{{ data.todayTotal.toFixed(2) }}元</div>
            <div style="width: 100px; cursor: pointer" @click="loadTodayTotal">点击更新</div>
          </div>
          <div style="margin-top: 10px; color: #8c939d">北京时间：{{ data.time }}</div>
        </div>
      </div> -->
      <!-- 炫酷今日票房模块 -->
<div style="margin-top: 50px; background: linear-gradient(135deg, #ff6b6b 0%, #ee5a52 100%); border-radius: 15px; padding: 25px; position: relative; overflow: hidden; box-shadow: 0 8px 25px rgba(255,107,107,0.3);">
  <!-- 装饰性背景元素 -->
  <div style="position: absolute; top: -30px; right: -30px; width: 100px; height: 100px; background: rgba(255,255,255,0.1); border-radius: 50%;"></div>
  <div style="position: absolute; bottom: -20px; left: -20px; width: 80px; height: 80px; background: rgba(255,255,255,0.08); border-radius: 50%;"></div>
  <!-- 电影票样式标签 -->
  <div style="position: absolute; top: 15px; left: 15px; background: white; color: #ff6b6b; font-size: 14px; font-weight: bold; padding: 5px 15px; border-radius: 20px; transform: rotate(-5deg); box-shadow: 0 3px 10px rgba(0,0,0,0.1);">
    🎬 实时票房
  </div>
  <div style="display: flex; align-items: center; margin-bottom: 20px; position: relative;">
    <div style="background: white; color: #ff6b6b; width: 50px; height: 50px; border-radius: 12px; display: flex; align-items: center; justify-content: center; font-size: 24px; margin-right: 15px; box-shadow: 0 4px 12px rgba(0,0,0,0.15);">
      💰
    </div>
    <div style="flex: 1">
      <div style="font-size: 20px; font-weight: bold; color: white; margin-bottom: 5px;">今日总票房</div>
      <div style="font-size: 14px; color: rgba(255,255,255,0.8);">实时更新，数据精准</div>
    </div>
  </div>
  <!-- 票房金额 -->
  <div style="background: rgba(255,255,255,0.15); border-radius: 12px; padding: 20px; margin-bottom: 15px; border: 2px dashed rgba(255,255,255,0.3);">
    <div style="font-size: 32px; font-weight: bold; color: white; text-align: center; text-shadow: 0 2px 10px rgba(0,0,0,0.2);">
      {{ data.todayTotal.toFixed(2) }}<span style="font-size: 20px; margin-left: 5px;">元</span>
    </div>
  </div>
  <!-- 时间和更新按钮 -->
  <div style="display: flex; justify-content: space-between; align-items: center;">
    <div style="color: white; font-size: 14px; background: rgba(255,255,255,0.1); padding: 8px 15px; border-radius: 20px;">
      ⏰ {{ data.time }}
    </div>
    <div @click="loadTodayTotal"
         style="background: white; color: #ff6b6b; padding: 10px 25px; border-radius: 25px; font-size: 16px; font-weight: bold; cursor: pointer; transition: all 0.3s; box-shadow: 0 4px 15px rgba(0,0,0,0.2);"
         @mouseover="this.style.transform='translateY(-3px)'; this.style.boxShadow='0 6px 20px rgba(0,0,0,0.25)'"
         @mouseout="this.style.transform='translateY(0)'; this.style.boxShadow='0 4px 15px rgba(0,0,0,0.2)'">
      🔄 立即更新
    </div>
  </div>
  <!-- 底部装饰 -->
  <div style="position: absolute; bottom: 0; left: 0; right: 0; height: 5px; background: linear-gradient(90deg, #ff6b6b, #ffd166, #ff6b6b); border-radius: 0 0 15px 15px;"></div>
</div>

      <div style="display: flex; align-items: center; margin-top: 50px">
        <div style="flex: 1; font-size: 22px; color: #ef4238">总评分Top 10</div>
        <div style="width: 100px; text-align: right; color: #ef4238; cursor: pointer" @click="$router.push('/front/charts')">查看完整榜单 ></div>
      </div>
      <div style="margin-top: 20px; border: 1px solid #dddddd; padding: 20px; border-radius: 5px">
        <div style="display: flex; grid-gap: 20px; margin-bottom: 20px">
          <img :src="data.firstScore.img" alt="" style="width: 80px; height: 80px">
          <div style="flex: 1; width: 0">
            <div style="font-size: 22px;cursor: pointer;" class="line1"@click="navTo('/front/filmDetail?id=' + data.firstScore.id)">{{ data.firstScore.title }}</div>
            <div style="margin-top: 10px; color: orange; font-size: 18px; font-weight: bold">{{ (data.firstScore.score * 1).toFixed(1) }}分</div>
          </div>
        </div>
        <div style="display: flex; grid-gap: 10px; margin-bottom: 20px" v-for="(item, index) in data.topScore">
          <div style="width: 15px; font-size: 16px">{{ index + 2 }}</div>
          <div style="flex: 1; cursor: pointer; font-size: 16px" class="line1" @click="navTo('/front/filmDetail?id=' + item.id)">{{ item.title }}</div>
          <div style="width: 70px; text-align: right; color: darkorange">{{ (item.score * 1).toFixed(1) }}分</div>
        </div>
      </div>
    </div>
    



  </div>
</template>
<script setup>
import router from "@/router/index.js";
import { reactive,ref, onMounted,onUnmounted } from "vue";
import request from "@/utils/request.js";
import {ElMessage} from "element-plus";

const data = reactive({
  user: JSON.parse(localStorage.getItem('xm-user') || '{}'),
  data1: [],
  data2: [],
  data3:[],
  playingData: [],
  noPlayData: [],
  recommendList :[],
  topTotal: [],
  firstTotal: {},
  topScore: [],
  firstScore: {},
  todayTotal: 0,
  time: null,
})

const loadTodayTotal = () => {
  request.get('/orders/todayTotal').then(res => {
    if (res.code === '200') {
      data.todayTotal = res.data.total
      data.time = res.data.time
    } else {
      ElMessage.error(res.msg)
    }
  })
}
loadTodayTotal()
const loadTotal = () => {
  request.get('/film/selectTotalTop').then(res => {
    if (res.code === '200') {
      data.firstTotal = res.data[0]
      data.topTotal = res.data.slice(1, res.data.length)
    } else {
      ElMessage.error(res.msg)
    }
  })
}
const loadScore = () => {
  request.get('/film/selectScoreTop').then(res => {
    if (res.code === '200') {
      data.firstScore = res.data[0]
      data.topScore = res.data.slice(1, res.data.length)
    } else {
      ElMessage.error(res.msg)
    }
  })
}
loadTotal()
loadScore()

const navTo = (url) => {
  location.href = url
}
const load = () => {
  request.get('/film/selectAll').then(res => {
    if (res.code === '200') {
      data.data1 = res.data.filter(v => v.status === '已上映')
      data.data2 = res.data.filter(v => v.status === '待上映')
      // 如果多出8个，我们切割一下
      if (data.data1 && data.data1.length > 8) {
        data.playingData = data.data1.slice(0, 8)
      } else {
        data.playingData = data.data1
      }
      // 如果多出8个，我们切割一下
      if (data.data2 && data.data2.length > 8) {
        data.noPlayData = data.data2.slice(0, 8)
      } else {
        data.noPlayData = data.data2
      }
    } else {
      ElMessage.error(res.msg)
    }
  })
}
load()

// 获取协同过滤推荐
const loadRecommendations = () => {
  request.get('/recommend/collaborative', { 
    params: { 
     userId: data.user.id, 
    } 
  }).then(res => {
    if (res.code === '200') {
       data.data3 = res.data.filter(v => v.status === '已上映')
      if (data.data3 && data.data3.length > 8) {
        data.recommendList = data.data3.slice(0, 8)
      } else {
        data.recommendList = data.data3
      }
    }else {
      ElMessage.error(res.msg)
    }
  });
}
loadRecommendations()




//第四组跑马灯
const films = ref([])
const marqueeRef = ref(null)
const translateX = ref(0)
let autoScrollInterval = null

// 获取电影数据
onMounted(() => {
  request.get('/film/selectAll').then(res => {
    if (res.code === '200') {
      films.value = res.data || []
      startAutoScroll() // 开始自动滚动
    }
  })
})

// 开始自动滚动（跑马功能）
const startAutoScroll = () => {
  const speed = 0.4 // 每秒移动24px
  
  autoScrollInterval = setInterval(() => {
    translateX.value -= speed
    
    // 重置位置实现无缝循环
    if (Math.abs(translateX.value) >= films.value.length * 220) {
      translateX.value = 0
    }
  }, 16) // 60fps
}

// 停止自动滚动
const stopAutoScroll = () => {
  if (autoScrollInterval) {
    clearInterval(autoScrollInterval)
    autoScrollInterval = null
  }
}

// 向左滚动（用户点击按钮）
const scrollLeft = () => {
  translateX.value += 400
  if (translateX.value > 0) translateX.value = 0
}

// 向右滚动（用户点击按钮）
const scrollRight = () => {
  translateX.value -= 400
}

// 鼠标悬停暂停
const handleMouseEnter = () => {
  stopAutoScroll()
}

const handleMouseLeave = () => {
  startAutoScroll()
}

// 组件卸载时清理
onUnmounted(() => {
  stopAutoScroll()
})

// 添加鼠标事件监听
onMounted(() => {
  if (marqueeRef.value) {
    marqueeRef.value.addEventListener('mouseenter', handleMouseEnter)
    marqueeRef.value.addEventListener('mouseleave', handleMouseLeave)
  }
})

</script>



<style>
.line1 {
  overflow:hidden;
  text-overflow:ellipsis;
  white-space:nowrap;
}








/* 跑马效果图 */
 .film-marquee-with-buttons {
  position: relative;
  width: 100%;
  /* 移除固定高度，改为min-height */
  min-height: 300px; /* 或者完全移除height属性 */
   /* background: linear-gradient(to right, #1e3c72, #2a5298); */
   background: linear-gradient(to right, #c91111, #ffde7a);
  border-radius: 12px;
  overflow: hidden;
  margin: 20px 0;
  padding: 20px 60px; /* 改为padding，而不是容器内padding */
}

.nav-btn {
  position: absolute;
  top: 50%;
  transform: translateY(-50%);
  width: 50px;
  height: 70px;
  background: rgba(0, 0, 0, 0.6);
  border: none;
  color: white;
  font-size: 28px;
  cursor: pointer;
  z-index: 10;
  transition: all 0.3s ease;
  display: flex;
  align-items: center;
  justify-content: center;
}

.nav-btn:hover {
  background: rgba(0, 0, 0, 0.9);
}

.left-btn {
  left: 0;
  border-radius: 0 8px 8px 0;
}

.right-btn {
  right: 0;
  border-radius: 8px 0 0 8px;
}

/* 关键修改2：让容器自适应高度 */
.marquee-container {
  width: 100%;
  /* 不要设置固定高度 */
  overflow: hidden;
  position: relative;
}

/* 关键修改3：调整轨道样式 */
.marquee-track {
  display: flex;
  gap: 25px;
  /* 改为内边距，而不是定位 */
  padding: 10px 0;
  will-change: transform;
  transition: transform 0.5s ease;
}

/* 关键修改4：调整卡片样式 */
.film-card {
  flex-shrink: 0;
  width: 200px;
  /* 改为固定高度或min-height */
  height: 280px; /* 或改为 min-height: 280px */
  position: relative;
  cursor: pointer;
  transition: transform 0.3s ease;
}

/* 添加图片包装器 */
.image-wrapper {
  width: 100%;
  height: 100%;
  overflow: hidden;
  border-radius: 10px;
}

.film-card img {
  width: 100%;
  height: 100%;
  object-fit: cover; /* 确保图片完整显示 */
  border-radius: 10px;
  box-shadow: 0 8px 25px rgba(0,0,0,0.15);
  transition: transform 0.3s ease;
}

.film-card:hover img {
  transform: scale(1.05);
}

.film-title {
  position: absolute;
  bottom: 0;
  left: 0;
  right: 0;
  background: linear-gradient(transparent, rgba(0,0,0,0.8));
  color: white;
  padding: 15px 10px 10px;
  text-align: center;
  font-size: 14px;
  font-weight: bold;
  border-radius: 0 0 10px 10px;
}
</style>