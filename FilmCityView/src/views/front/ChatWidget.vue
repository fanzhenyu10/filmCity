<template>
  <div class="chat-container">
    <!-- 客服按钮 -->
    <button class="chat-btn" @click="toggleChat">
      🤖 AI客服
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
import { ref } from 'vue'
import request from '@/utils/request'

const showChat = ref(false)
const inputText = ref('')
const isLoading = ref(false)
const messages = ref([
  { 
    text: '😂 您好！我是基于智谱GLM-4模型的AI智能客服。\n\n我可以为您提供：\n✨ 产品咨询\n🎬 电影推荐\n💰 价格信息\n⏰ 服务时间\n📞 联系方式\n\n有什么可以帮助您的吗？', 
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