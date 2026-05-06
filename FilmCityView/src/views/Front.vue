<template>
  <div>
    <div>
    <div style="text-align: right;">
          <iframe width="700" scrolling="no" height="60" frameborder="0" src="http://i.tianqi.com/index.php?c=code&amp;id=12&amp;num=5"></iframe>
      </div>
      </div>
    <div class="front-header">
      <div class="front-header-left">
        <div class="title">电影院购票管理系统</div>
      </div>
      <div class="front-header-center">
        <el-menu :default-active="router.currentRoute.value.path" router mode="horizontal">
          <el-menu-item index="/front/home">首页</el-menu-item>
          <el-menu-item index="/front/film">电影</el-menu-item>
          <el-menu-item index="/front/cinema">电影院</el-menu-item>
          <el-menu-item index="/front/pointsmall">积分商城</el-menu-item>
          <el-menu-item index="/front/orders">购票记录</el-menu-item>
          <el-menu-item index="/front/mycoupon">我的优惠卷</el-menu-item>
          <el-menu-item index="/front/charts">排行榜</el-menu-item>
          <!-- <el-menu-item index="/front/pointsmall">积分商城</el-menu-item> -->
        </el-menu>
      </div>
      <div style="width: 450px">
        <el-input style="width: 250px; margin-right: 5px" size="large" v-model="data.title"></el-input>
        <el-button type="primary" size="large" @click="navTo('/front/search?title=' + data.title)">搜索</el-button>
      </div>
      <div class="front-header-right">
        <!-- <div v-if="!data.user.id">
          <el-button @click="router.push('/login')">登录</el-button>
          <el-button @click="router.push('/register')">注册</el-button>
        </div> -->
        <!-- <div v-else> -->
          <div>
          <el-dropdown style="cursor: pointer; height: 60px">
            <div style="display: flex; align-items: center">
              <img style="width: 40px; height: 40px; border-radius: 50%;" :src="data.user.avatar" alt="">
              <span style="margin-left: 5px;flex-shrink: 0;">{{ data.user.name }}</span>
              <el-icon><arrow-down /></el-icon>
            </div>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item @click="router.push('/front/person')">个人资料</el-dropdown-item>
              </el-dropdown-menu>
              <el-dropdown-menu>
                <el-dropdown-item @click="router.push('/front/collect')">想看列表</el-dropdown-item>
              </el-dropdown-menu>
                <el-dropdown-menu>
                <el-dropdown-item @click="router.push('/front')">系统公告</el-dropdown-item>
              </el-dropdown-menu>
              <el-dropdown-menu>
                <el-dropdown-item @click="router.push('/front/password')">修改密码</el-dropdown-item>
              </el-dropdown-menu>
              <el-dropdown-menu>
                <el-dropdown-item @click="logout">退出登录</el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
        </div>
      </div>
    </div>
    <div class="main-body">
      <RouterView @updateUser="updateUser" />
      <!-- <div style="background-color: #3c3c3c;height: 400px;margin-top: 40px">
    <div style="background: linear-gradient(135deg, #2c2c2c, #4a4a4a); height: 400px; margin-top: 40px; display: flex; align-items: center; justify-content: center; flex-direction: column; gap: 12px;">
    <div style="color: #9e9e9e; font-size: 13px;">享受光影 · 美好生活</div>
    <div style="color: #6b6b6b; font-size: 11px;">© 电影院购票管理系统</div>
      </div>
      </div> -->
      <div style="background-color: #3c3c3c; height: 400px; margin-top: 40px; position: relative; overflow: hidden;">
  <!-- 动态光晕背景 -->
  <div style="position: absolute; top: 0; left: 0; width: 100%; height: 100%; background: radial-gradient(circle at 20% 50%, rgba(255,100,100,0.1), transparent 50%), radial-gradient(circle at 80% 50%, rgba(100,150,255,0.1), transparent 50%);"></div>
  <!-- 闪烁星星效果 (静态但精致) -->
  <div style="position: absolute; top: 20%; left: 15%; width: 2px; height: 2px; background: #ffaa66; border-radius: 50%; box-shadow: 0 0 6px #ffaa66;"></div>
  <div style="position: absolute; top: 65%; left: 85%; width: 2px; height: 2px; background: #ff8866; border-radius: 50%; box-shadow: 0 0 6px #ff8866;"></div>
  <div style="position: absolute; top: 45%; left: 92%; width: 1px; height: 1px; background: #ffffff; border-radius: 50%; box-shadow: 0 0 4px #fff;"></div>
  <div style="position: absolute; top: 75%; left: 12%; width: 1.5px; height: 1.5px; background: #ffcc99; border-radius: 50%; box-shadow: 0 0 5px #ffcc99;"></div>
  <div style="position: absolute; top: 30%; left: 88%; width: 1px; height: 1px; background: #fff; border-radius: 50%;"></div>
  <!-- 主内容区：渐变发光文字 + 动态线条 -->
  <div style="position: relative; height: 100%; display: flex; align-items: center; justify-content: center; flex-direction: column; gap: 20px;">
    <!-- 装饰光环背景 -->
    <div style="position: absolute; width: 300px; height: 300px; background: radial-gradient(circle, rgba(255,100,100,0.15), transparent 70%); border-radius: 50%;"></div>
    <!-- 主标题：渐变色+发光 -->
    <div style="background: linear-gradient(135deg, #ffaa66, #ff6680, #aa66ff); -webkit-background-clip: text; background-clip: text; color: transparent; font-size: 28px; font-weight: 600; letter-spacing: 6px; text-shadow: 0 0 20px rgba(255,100,100,0.5);">
      CINEMA PARADISE
    </div>
    <!-- 装饰线条组 -->
    <div style="display: flex; align-items: center; gap: 15px;">
      <div style="width: 60px; height: 2px; background: linear-gradient(90deg, transparent, #ff8866, #ff6680);"></div>
      <div style="width: 8px; height: 8px; background: #ff8866; transform: rotate(45deg); box-shadow: 0 0 8px #ff6680;"></div>
      <div style="width: 60px; height: 2px; background: linear-gradient(270deg, transparent, #ff8866, #ff6680);"></div>
    </div>
    <!-- 副标题 -->
    <div style="color: #ffccaa; font-size: 14px; letter-spacing: 2px; text-shadow: 0 0 5px rgba(255,100,100,0.5);">享受光影 · 美好生活</div>
    <!-- 底部装饰小圆点组 -->
    <div style="display: flex; gap: 12px; margin-top: 8px;">
      <div style="width: 6px; height: 6px; background: #ff8866; border-radius: 50%; box-shadow: 0 0 6px #ff6680;"></div>
      <div style="width: 6px; height: 6px; background: #ffaa66; border-radius: 50%; box-shadow: 0 0 6px #ffaa66;"></div>
      <div style="width: 6px; height: 6px; background: #ff6680; border-radius: 50%; box-shadow: 0 0 6px #ff6680;"></div>
    </div>

    <!-- 版权信息 -->
    <div style="color: #aa88aa; font-size: 11px; margin-top: 20px; opacity: 0.8;">© 电影院购票管理系统</div>
  </div>
  <!-- 底部光边 -->
  <div style="position: absolute; bottom: 0; left: 0; width: 100%; height: 3px; background: linear-gradient(90deg, #ff6680, #ffaa66, #aa66ff, #ff6680);"></div>
</div>
    </div>
  </div>

<!-- ai聊天助手 -->
  <div class="chat-container">
    <!-- 客服按钮 -->
    <button class="chat-btn" @click="toggleChat">
      🤖 AI聊天助手
    </button>
    
    <!-- 聊天窗口 -->
    <div v-if="showChat" class="chat-box">
      <!-- 消息区域 -->
      <div class="messages">
        <div v-for="(msg, i) in messages" :key="i" :class="['message', msg.type]">
          <div class="bubble">{{ msg.text }}</div>
          <div v-if="msg.loading" class="loading">AI正在思考...</div>
        </div>
      </div>
      
      <!-- 输入区域 -->
      <div class="input-box">
        <input 
          v-model="inputText" 
          @keyup.enter="sendMessage" 
          placeholder="输入问题，AI会为您解答..."
          :disabled="isLoading"
        >
        <button @click="sendMessage" :disabled="isLoading">
          {{ isLoading ? '思考中...' : '发送' }}
        </button>
      </div>
    </div>
  </div>
</template>

<script setup>
  import router from "@/router/index.js";
  import { reactive } from "vue";
  import request from "@/utils/request.js";
  import { ref } from 'vue';

  const data = reactive({
    user: JSON.parse(localStorage.getItem('xm-user') || '{}'),
    top: '',
    noticeData: [],
    title: null,
  })
  const navTo = (url) => {
    location.href = url
  }
  const logout = () => {
    localStorage.removeItem('xm-user')
    router.push('/login')
  }

  const updateUser = () => {
    data.user =  JSON.parse(localStorage.getItem('xm-user') || '{}')
  }

  const loadNotice = () => {
    request.get('/notice/selectAll').then(res => {
      data.noticeData = res.data
      let i = 0
      if (data.noticeData && data.noticeData.length) {
        data.top = data.noticeData[0].content
        setInterval(() => {
          data.top = data.noticeData[i].content
          i++
          if (i === data.noticeData.length) {
            i = 0
          }
        }, 2500)
      }
    })
  }
  // loadNotice()


/////////ai聊天助手
  const showChat = ref(false)
const inputText = ref('')
const isLoading = ref(false)
const messages = ref([
  { 
    text: '🤖 您好！我是基于智谱GLM-4模型的AI智能客服。\n\n我可以为您提供：\n✨ 产品咨询\n🎬 电影推荐\n💰 价格信息\n⏰ 服务时间\n📞 联系方式\n\n有什么可以帮助您的吗？', 
    type: 'bot' 
  }
])

// 切换显示/隐藏聊天窗口
const toggleChat = () => {
  showChat.value = !showChat.value
}

// 发送消息
const sendMessage = async () => {
  if (!inputText.value.trim() || isLoading.value) return
  
  const userMsg = inputText.value
  
  // 1. 添加用户消息
  messages.value.push({
    text: userMsg,
    type: 'user'
  })
  
  inputText.value = ''
  
  // 2. 添加加载状态消息
  const loadingMsg = {
    text: '🤔 AI正在思考中，请稍候...',
    type: 'bot',
    loading: true,
    id: Date.now() // 添加唯一ID
  }
  messages.value.push(loadingMsg)
  isLoading.value = true
  
  try {
    // 3. 调用AI接口（主接口）
    const res = await request.post('/api/chat/ai', {
      message: userMsg
    })
    
    console.log('AI响应:', res)
    
    // 4. 移除加载消息（根据ID）
    messages.value = messages.value.filter(m => m.id !== loadingMsg.id)
    
    if (res && res.code === '200') {
      // 成功获取AI回复
      messages.value.push({
        text: formatAIResponse(res.data?.reply),
        type: 'bot'
      })
    } else {
      // AI接口返回业务错误
      await handleAIError(userMsg, res)
    }
    
  } catch (error) {
    console.error('AI请求失败:', error)
    
    // 移除加载消息
    messages.value = messages.value.filter(m => m.id !== loadingMsg.id)
    
    // 处理网络错误
    await handleNetworkError(userMsg, error)
  } finally {
    isLoading.value = false
  }
}

// 格式化AI回复（保持格式）
const formatAIResponse = (reply) => {
  if (!reply) return '收到您的消息'
  
  // 确保回复有良好的格式
  return reply.replace(/\n\s*\n/g, '\n\n') // 合并多个空行
}

// 处理AI服务错误
const handleAIError = async (userMsg, errorResponse) => {
  const errorMsg = errorResponse?.message || 'AI服务暂时不可用'
  
  // 显示错误信息
  messages.value.push({
    text: `⚠️ AI服务异常: ${errorMsg}\n正在尝试备用方案...`,
    type: 'bot',
    isError: true
  })
  
  // 等待1秒后尝试备用接口
  setTimeout(async () => {
    try {
      const res = await request.post('/api/chat/simple', {
        message: userMsg
      })
      
      if (res && res.code === '200') {
        // 更新最后一条消息（替换错误信息）
        messages.value = messages.value.filter(m => !m.isError)
        messages.value.push({
          text: `🔄 已切换到备用AI服务：\n${res.data?.reply}`,
          type: 'bot'
        })
      }
    } catch (backupError) {
      console.error('备用服务也失败:', backupError)
    }
  }, 1000)
}

// 处理网络错误
const handleNetworkError = async (userMsg, error) => {
  const errorText = error.message.includes('Network Error') 
    ? '网络连接失败，请检查网络设置' 
    : `请求失败: ${error.message}`
  
  messages.value.push({
    text: `❌ ${errorText}\n\n💡 建议：\n1. 检查网络连接\n2. 稍后重试\n3. 联系技术支持`,
    type: 'bot',
    isError: true
  })
}

// 测试AI连接
const testAIConnection = async () => {
  try {
    const loadingMsg = {
      text: '🔄 正在测试AI连接...',
      type: 'bot',
      loading: true,
      id: Date.now()
    }
    messages.value.push(loadingMsg)
    
    const res = await request.post('/api/chat/test-ai-connection', {
      message: '测试连接'
    })
    
    messages.value = messages.value.filter(m => m.id !== loadingMsg.id)
    
    if (res && res.code === '200') {
      messages.value.push({
        text: res.data?.reply || '✅ AI连接测试成功',
        type: 'bot'
      })
    } else {
      messages.value.push({
        text: `❌ AI连接测试失败: ${res?.message}`,
        type: 'bot',
        isError: true
      })
    }
  } catch (error) {
    messages.value.push({
      text: `❌ 测试失败: ${error.message}`,
      type: 'bot',
      isError: true
    })
  }
}

// 组件挂载时测试连接
import { onMounted } from 'vue'
onMounted(() => {
  console.log('AI客服组件已加载')
  // 可以在这里添加自动测试
  // setTimeout(() => testAIConnection(), 1000)
})
</script>

<style scoped>
@import "@/assets/css/front.css";





.chat-container {
  position: fixed;
  bottom: 20px;
  right: 20px;
  z-index: 1000;
}

.chat-btn {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: white;
  border: none;
  padding: 12px 24px;
  border-radius: 25px;
  cursor: pointer;
  font-size: 16px;
  box-shadow: 0 4px 15px rgba(102, 126, 234, 0.4);
  transition: transform 0.2s;
}

.chat-btn:hover {
  transform: translateY(-2px);
}

.chat-box {
  width: 400px;
  height: 550px;
  background: white;
  border-radius: 15px;
  box-shadow: 0 10px 30px rgba(0,0,0,0.15);
  margin-bottom: 10px;
  display: flex;
  flex-direction: column;
  overflow: hidden;
}

.messages {
  flex: 1;
  padding: 20px;
  overflow-y: auto;
  background: linear-gradient(180deg, #f8f9fa 0%, #ffffff 100%);
}

/* 自定义滚动条 */
.messages::-webkit-scrollbar {
  width: 6px;
}

.messages::-webkit-scrollbar-track {
  background: #f1f1f1;
  border-radius: 3px;
}

.messages::-webkit-scrollbar-thumb {
  background: #c1c1c1;
  border-radius: 3px;
}

.messages::-webkit-scrollbar-thumb:hover {
  background: #a8a8a8;
}

.message {
  margin-bottom: 15px;
  animation: fadeIn 0.3s ease;
}

@keyframes fadeIn {
  from { opacity: 0; transform: translateY(10px); }
  to { opacity: 1; transform: translateY(0); }
}

.message.user {
  text-align: right;
}

.message.bot {
  text-align: left;
}

.bubble {
  display: inline-block;
  max-width: 85%;
  padding: 12px 18px;
  border-radius: 18px;
  word-break: break-word;
  line-height: 1.6;
  white-space: pre-line;
  font-size: 14px;
}

.message.user .bubble {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: white;
  border-bottom-right-radius: 5px;
  box-shadow: 0 2px 5px rgba(102, 126, 234, 0.3);
}

.message.bot .bubble {
  background: white;
  color: #333;
  border: 1px solid #e1e5eb;
  border-bottom-left-radius: 5px;
  box-shadow: 0 2px 8px rgba(0,0,0,0.06);
}

/* 错误消息样式 */
.message.bot .bubble[data-is-error] {
  background: #fff5f5;
  border-color: #fed7d7;
  color: #c53030;
}

.loading {
  color: #718096;
  font-size: 13px;
  padding: 8px 12px;
  font-style: italic;
  display: flex;
  align-items: center;
  gap: 8px;
}

.loading::before {
  content: '';
  width: 16px;
  height: 16px;
  border: 2px solid #e2e8f0;
  border-top-color: #667eea;
  border-radius: 50%;
  animation: spin 1s linear infinite;
}

@keyframes spin {
  to { transform: rotate(360deg); }
}

.input-box {
  padding: 15px 20px;
  border-top: 1px solid #e9ecef;
  background: white;
  display: flex;
  gap: 10px;
  align-items: center;
}

.input-box input {
  flex: 1;
  padding: 12px 18px;
  border: 2px solid #e2e8f0;
  border-radius: 25px;
  outline: none;
  font-size: 14px;
  transition: all 0.3s;
  background: #f8fafc;
}

.input-box input:focus {
  border-color: #667eea;
  background: white;
  box-shadow: 0 0 0 3px rgba(102, 126, 234, 0.1);
}

.input-box input:disabled {
  background: #edf2f7;
  cursor: not-allowed;
  opacity: 0.7;
}

.input-box button {
  padding: 12px 24px;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: white;
  border: none;
  border-radius: 25px;
  cursor: pointer;
  font-size: 14px;
  font-weight: 500;
  transition: all 0.3s;
  min-width: 80px;
  display: flex;
  justify-content: center;
  align-items: center;
}

.input-box button:hover:not(:disabled) {
  transform: translateY(-1px);
  box-shadow: 0 4px 12px rgba(102, 126, 234, 0.3);
}

.input-box button:active:not(:disabled) {
  transform: translateY(0);
}

.input-box button:disabled {
  opacity: 0.6;
  cursor: not-allowed;
  background: #a0aec0;
}

/* 响应式设计 */
@media (max-width: 480px) {
  .chat-container {
    bottom: 10px;
    right: 10px;
  }
  
  .chat-box {
    width: calc(100vw - 20px);
    height: 70vh;
    margin: 0 10px 10px 0;
  }
  
  .chat-btn {
    padding: 10px 20px;
    font-size: 14px;
  }
}
</style>