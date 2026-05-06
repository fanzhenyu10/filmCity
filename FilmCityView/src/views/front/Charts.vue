<!-- <template>
  <div style="width: 80%; margin: 20px auto">
    <el-row :gutter="30">
      <el-col :span="12">
        <div class="card" style="font-size: 20px; line-height: 50px; background-color: #f1e3bf; font-weight: bold; color: red; text-align: center">总票房 Top榜</div>
        <div class="card">
          <div style="display: flex; align-items: center; padding: 10px; border-bottom: 1px solid #cccccc" v-for="(item, index) in data.topTotal">
            <div style="width: 50px">
              <div v-if="index === 0" style="height: 40px; width: 40px; background-color: red; color: white; border-radius: 5px; line-height: 40px; text-align: center; font-size: 20px; font-weight: bold">{{ index + 1 }}</div>
              <div v-else-if="index === 1" style="height: 40px; width: 40px; background-color: darkorange; color: white; border-radius: 5px; line-height: 40px; text-align: center; font-size: 20px; font-weight: bold">{{ index + 1 }}</div>
              <div v-else-if="index === 2" style="height: 40px; width: 40px; background-color: orange; color: white; border-radius: 5px; line-height: 40px; text-align: center; font-size: 20px; font-weight: bold">{{ index + 1 }}</div>
              <div v-else style="height: 40px; width: 40px; background-color: #d9d9d9; color: #666666; border-radius: 5px; line-height: 40px; text-align: center; font-size: 20px; font-weight: bold">{{ index + 1 }}</div>
            </div>
            <div style="width: 100px; text-align: center">
              <img :src="item.img" alt="" style="height: 100px; width: 80px; border-radius: 5px">
            </div>
            <div style="flex: 1; margin-left: 10px">
              <div style="font-weight: bold; font-size: 18px">{{ item.title }}</div>
              <div style="font-size: 15px; margin-top: 10px; color: #666666">主演：
                <span v-if="item.actors && item.actors.length" v-for="it in item.actors" style="margin-right: 5px">{{ it }}</span>
                <span v-else>管理员暂未输入演职人员信息</span>
              </div>
              <div style="font-size: 15px; margin-top: 5px; color: #999999">上映时间：{{ item.start }}</div>
            </div>
            <div style="width: 200px; font-size: 18px; color: red; text-align: right">
              总票房：<span style="font-size: 22px; font-weight: bold">{{ item.total }}</span>元
            </div>
          </div>
        </div>
      </el-col>
      <el-col :span="12">
        <div class="card" style="font-size: 20px; line-height: 50px; background-color: #f1e3bf; font-weight: bold; color: red; text-align: center">评分 Top榜</div>
        <div class="card">
          <div style="display: flex; align-items: center; padding: 10px; border-bottom: 1px solid #cccccc" v-for="(item, index) in data.topScore">
            <div style="width: 50px">
              <div v-if="index === 0" style="height: 40px; width: 40px; background-color: red; color: white; border-radius: 5px; line-height: 40px; text-align: center; font-size: 20px; font-weight: bold">{{ index + 1 }}</div>
              <div v-else-if="index === 1" style="height: 40px; width: 40px; background-color: darkorange; color: white; border-radius: 5px; line-height: 40px; text-align: center; font-size: 20px; font-weight: bold">{{ index + 1 }}</div>
              <div v-else-if="index === 2" style="height: 40px; width: 40px; background-color: orange; color: white; border-radius: 5px; line-height: 40px; text-align: center; font-size: 20px; font-weight: bold">{{ index + 1 }}</div>
              <div v-else style="height: 40px; width: 40px; background-color: #d9d9d9; color: #666666; border-radius: 5px; line-height: 40px; text-align: center; font-size: 20px; font-weight: bold">{{ index + 1 }}</div>
            </div>
            <div style="width: 100px; text-align: center">
              <img :src="item.img" alt="" style="height: 100px; width: 80px; border-radius: 5px">
            </div>
            <div style="flex: 1; margin-left: 10px">
              <div style="font-weight: bold; font-size: 18px">{{ item.title }}</div>
              <div style="font-size: 15px; margin-top: 10px; color: #666666">主演：
                <span v-if="item.actors && item.actors.length" v-for="it in item.actors" style="margin-right: 5px">{{ it }}</span>
                <span v-else>管理员暂未输入演职人员信息</span>
              </div>
              <div style="font-size: 15px; margin-top: 5px; color: #999999">上映时间：{{ item.start }}</div>
            </div>
            <div style="width: 200px; font-size: 20px; color: orange; text-align: right; font-weight: bold">
              <span style="font-size: 30px">{{ item.score.toFixed(1) }}</span> 分
            </div>
          </div>
        </div>
      </el-col>
    </el-row>
  </div>
</template> -->

<template>
  <div style="width: 80%; margin: 20px auto">
    <el-row :gutter="30">
      <el-col :span="12">
        <div class="total-header">总票房 Top榜</div>
        <div class="total-content">
          <div v-for="(item, index) in data.topTotal" :key="item.id" class="total-item">
            <div style="width: 50px">
              <div class="rank-box" :class="'rank-' + (index + 1)">
                {{ index + 1 }}
              </div>
            </div>
            <div style="width: 100px; text-align: center">
              <img :src="item.img" alt="" class="poster-img">
            </div>
            <div style="flex: 1; margin-left: 10px">
              <div class="movie-title">{{ item.title }}</div>
              <div class="movie-actors">
                主演：
                <span v-if="item.actors && item.actors.length" v-for="it in item.actors" style="margin-right: 5px">{{ it }}</span>
                <span v-else>管理员暂未输入演职人员信息</span>
              </div>
              <div class="movie-start">上映时间：{{ item.start }}</div>
            </div>
            <div style="width: 200px; text-align: right">
              <div class="money-icon">💰</div>
              <div class="total-money">{{ item.total }}<span class="money-unit">元</span></div>
            </div>
          </div>
        </div>
      </el-col>
      <el-col :span="12">
        <div class="score-header">评分 Top榜</div>
        <div class="score-content">
          <div v-for="(item, index) in data.topScore" :key="item.id" class="score-item">
            <div style="width: 50px">
              <div class="rank-box" :class="'rank-' + (index + 1)">
                {{ index + 1 }}
              </div>
            </div>
            <div style="width: 100px; text-align: center">
              <img :src="item.img" alt="" class="poster-img">
            </div>
            <div style="flex: 1; margin-left: 10px">
              <div class="movie-title">{{ item.title }}</div>
              <div class="movie-actors">
                主演：
                <span v-if="item.actors && item.actors.length" v-for="it in item.actors" style="margin-right: 5px">{{ it }}</span>
                <span v-else>管理员暂未输入演职人员信息</span>
              </div>
              <div class="movie-start">上映时间：{{ item.start }}</div>
            </div>
            <div style="width: 200px; text-align: right">
              <div class="star-icon">⭐</div>
              <div class="score-number">{{ item.score.toFixed(1) }}<span class="score-unit">分</span></div>
            </div>
          </div>
        </div>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import {reactive, ref} from "vue";
import request from "@/utils/request.js";
import {ElMessage} from "element-plus";
import router from "@/router/index.js";

const data = reactive({
  topTotal: [],
  topScore: [],
})

const loadTotal = () => {
  request.get('/film/selectTotalTop').then(res => {
    if (res.code === '200') {
      data.topTotal = res.data
    } else {
      ElMessage.error(res.msg)
    }
  })
}
const loadScore = () => {
  request.get('/film/selectScoreTop').then(res => {
    if (res.code === '200') {
      data.topScore = res.data
    } else {
      ElMessage.error(res.msg)
    }
  })
}
loadTotal()
loadScore()
</script>


<style scoped>

/* 标题 */
.total-header, .score-header {
  font-size: 24px;
  font-weight: bold;
  line-height: 60px;
  text-align: center;
  border-radius: 15px 15px 0 0;
  color: white;
  text-shadow: 2px 2px 4px rgba(0,0,0,0.3);
  position: relative;
  overflow: hidden;
}

.total-header {
  background: linear-gradient(45deg, #ff6b6b, #ff8e8e);
}

.score-header {
  background: linear-gradient(45deg, #ffb347, #ffcc33);
}

/* 内容区域 */
.total-content, .score-content {
  background: white;
  border-radius: 0 0 15px 15px;
  padding: 20px;
  box-shadow: 0 10px 25px rgba(0,0,0,0.1);
}

.total-item, .score-item {
  display: flex;
  align-items: center;
  padding: 15px;
  margin-bottom: 15px;
  border-radius: 12px;
  transition: all 0.3s;
  border: 2px solid transparent;
}

.total-item:hover {
  background: #fff5f5;
  border-color: #ff6b6b;
  transform: translateX(10px);
}

.score-item:hover {
  background: #fff8e1;
  border-color: #ffb347;
  transform: translateX(10px);
}

/* 排名盒子 */
.rank-box {
  height: 45px;
  width: 45px;
  border-radius: 50%;
  line-height: 45px;
  text-align: center;
  font-size: 22px;
  font-weight: bold;
  color: white;
  box-shadow: 0 5px 15px rgba(0,0,0,0.2);
}

.rank-1 {
  background: radial-gradient(circle at 30% 30%, #ffd700, #ff6b00);
}

.rank-2 {
  background: radial-gradient(circle at 30% 30%, #c0c0c0, #808080);
}

.rank-3 {
  background: radial-gradient(circle at 30% 30%, #cd7f32, #8b4513);
}

.rank-4, .rank-5, .rank-6, .rank-7, .rank-8, .rank-9, .rank-10 {
  background: linear-gradient(135deg, #667eea, #764ba2);
}

/* 海报图片 */
.poster-img {
  height: 100px;
  width: 80px;
  border-radius: 10px;
  border: 3px solid white;
  box-shadow: 0 5px 15px rgba(0,0,0,0.2);
  transition: transform 0.3s;
}

.total-item:hover .poster-img {
  transform: rotate(5deg) scale(1.1);
}

.score-item:hover .poster-img {
  transform: rotate(-5deg) scale(1.1);
}

/* 电影信息 */
.movie-title {
  font-weight: bold;
  font-size: 18px;
  color: #333;
  margin-bottom: 8px;
}

.movie-actors {
  font-size: 14px;
  color: #666;
  margin-bottom: 5px;
}

.movie-start {
  font-size: 14px;
  color: #999;
}

/* 统计数据 */
.money-icon, .star-icon {
  font-size: 30px;
  margin-bottom: 5px;
}

.total-money {
  font-size: 28px;
  font-weight: bold;
  color: #ff6b6b;
}

.score-number {
  font-size: 28px;
  font-weight: bold;
  color: #ffb347;
}

.money-unit, .score-unit {
  font-size: 16px;
  color: #999;
  margin-left: 5px;
}

</style>