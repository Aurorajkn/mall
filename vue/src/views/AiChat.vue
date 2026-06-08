<template>
  <div class="ai-chat-page">
    <div class="page-header">
      <h2>智能导购</h2>
      <p>有什么可以帮您的吗？</p>
    </div>
    <div class="chat-container">
      <AiChat />
    </div>
  </div>
</template>

<script setup>
import AiChat from '../components/AiChat.vue';
</script>

<style scoped>
.ai-chat-page {
  padding: 20px;
  max-width: 1200px;
  margin: 0 auto;
}

.page-header {
  text-align: center;
  margin-bottom: 40px;
}

.page-header h2 {
  font-size: 24px;
  color: #333;
  margin-bottom: 10px;
}

.page-header p {
  font-size: 16px;
  color: #666;
}

.chat-container {
  display: flex;
  justify-content: center;
  align-items: center;
  min-height: 600px;
}
</style>