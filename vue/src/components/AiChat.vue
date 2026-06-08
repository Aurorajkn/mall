<template>
  <div class="ai-chat-container">
    <div class="chat-header">
      <h3>智能导购助手</h3>
    </div>
    <div class="chat-body" ref="chatBody">
      <div v-for="(msg, index) in messages" :key="index" :class="['message-item', msg.type]">
        <div class="message-content">{{ msg.content }}</div>
      </div>
    </div>
    <div class="chat-footer">
      <input 
        v-model="inputMessage" 
        type="text" 
        placeholder="请输入您的问题..." 
        @keyup.enter="sendMessage"
      >
      <button @click="sendMessage">发送</button>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, watch } from 'vue';
import axios from 'axios';

const messages = ref([
  { type: 'ai', content: '你好！我是商城智能导购助手，有什么可以帮您的吗？' }
]);
const inputMessage = ref('');
const chatBody = ref(null);

// 滚动到底部
const scrollToBottom = () => {
  setTimeout(() => {
    if (chatBody.value) {
      chatBody.value.scrollTop = chatBody.value.scrollHeight;
    }
  }, 100);
};

// 监听消息变化，自动滚动到底部
watch(messages, () => {
  scrollToBottom();
}, { deep: true });

// 发送消息
const sendMessage = async () => {
  if (!inputMessage.value.trim()) return;
  
  // 添加用户消息
  messages.value.push({ type: 'user', content: inputMessage.value });
  const userMessage = inputMessage.value;
  inputMessage.value = '';
  
  try {
    // 调用后端AI接口
    const response = await axios.post('/api/ai/chat', {
      userId: 1, // 实际项目中应该从登录状态获取
      message: userMessage
    });
    
    // 添加AI回复
    if (response.data.code === 200) {
      messages.value.push({ type: 'ai', content: response.data.data });
    } else {
      messages.value.push({ type: 'ai', content: '抱歉，AI服务暂时无法响应，请稍后再试。' });
    }
  } catch (error) {
    console.error('AI聊天请求失败:', error);
    messages.value.push({ type: 'ai', content: '网络错误，请稍后再试。' });
  }
};

onMounted(() => {
  scrollToBottom();
});
</script>

<style scoped>
.ai-chat-container {
  width: 100%;
  max-width: 400px;
  height: 500px;
  border: 1px solid #e0e0e0;
  border-radius: 8px;
  display: flex;
  flex-direction: column;
  box-shadow: 0 2px 10px rgba(0, 0, 0, 0.1);
}

.chat-header {
  background-color: #409EFF;
  color: white;
  padding: 15px;
  border-radius: 8px 8px 0 0;
}

.chat-header h3 {
  margin: 0;
  font-size: 16px;
  font-weight: 500;
}

.chat-body {
  flex: 1;
  padding: 15px;
  overflow-y: auto;
  background-color: #f5f7fa;
}

.message-item {
  margin-bottom: 15px;
  max-width: 80%;
}

.message-item.user {
  align-self: flex-end;
  margin-left: auto;
}

.message-item.ai {
  align-self: flex-start;
}

.message-content {
  padding: 10px 15px;
  border-radius: 18px;
  word-wrap: break-word;
}

.message-item.user .message-content {
  background-color: #409EFF;
  color: white;
  border-bottom-right-radius: 4px;
}

.message-item.ai .message-content {
  background-color: white;
  color: #333;
  border-bottom-left-radius: 4px;
  box-shadow: 0 1px 2px rgba(0, 0, 0, 0.1);
}

.chat-footer {
  display: flex;
  padding: 10px;
  border-top: 1px solid #e0e0e0;
  background-color: white;
  border-radius: 0 0 8px 8px;
}

.chat-footer input {
  flex: 1;
  padding: 10px;
  border: 1px solid #e0e0e0;
  border-radius: 20px;
  margin-right: 10px;
  outline: none;
}

.chat-footer input:focus {
  border-color: #409EFF;
}

.chat-footer button {
  background-color: #409EFF;
  color: white;
  border: none;
  border-radius: 20px;
  padding: 0 20px;
  cursor: pointer;
  transition: background-color 0.3s;
}

.chat-footer button:hover {
  background-color: #66b1ff;
}

.chat-footer button:active {
  background-color: #3a8ee6;
}
</style>