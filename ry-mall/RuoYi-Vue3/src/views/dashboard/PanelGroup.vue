<template>
  <el-row :gutter="40" class="panel-group">
    <el-col :xs="12" :sm="12" :lg="6" class="card-panel-col">
      <div class="card-panel" @click="handleSetLineChartData('newVisitis')">
        <div class="card-panel-icon-wrapper icon-blue">
          <svg-icon icon-class="shopping" class-name="card-panel-icon" />
        </div>
        <div class="card-panel-description">
          <div class="card-panel-text">今日订单</div>
          <count-to :start-val="0" :end-val="info.todayOrderCount" :duration="2000" class="card-panel-num" />
          <div class="card-panel-badge up">
             <i class="el-icon-top"></i> 15%
          </div>
        </div>
      </div>
    </el-col>

    <el-col :xs="12" :sm="12" :lg="6" class="card-panel-col">
      <div class="card-panel" @click="handleSetLineChartData('messages')">
        <div class="card-panel-icon-wrapper icon-purple">
          <svg-icon icon-class="money" class-name="card-panel-icon" />
        </div>
        <div class="card-panel-description">
          <div class="card-panel-text">今日销售额</div>
          <span class="card-panel-unit">¥</span>
          <count-to :start-val="0" :end-val="info.todaySales" :duration="2000" class="card-panel-num" />
          <div class="card-panel-badge up">
             <i class="el-icon-top"></i> 8.5%
          </div>
        </div>
      </div>
    </el-col>

    <el-col :xs="12" :sm="12" :lg="6" class="card-panel-col">
      <div class="card-panel" @click="handleSetLineChartData('purchases')">
        <div class="card-panel-icon-wrapper icon-cyan">
          <svg-icon icon-class="component" class-name="card-panel-icon" />
        </div>
        <div class="card-panel-description">
          <div class="card-panel-text">上架商品</div>
          <count-to :start-val="0" :end-val="info.totalProductCount" :duration="2000" class="card-panel-num" />
          <div class="card-panel-badge down">
             <i class="el-icon-bottom"></i> 1.2%
          </div>
        </div>
      </div>
    </el-col>

    <el-col :xs="12" :sm="12" :lg="6" class="card-panel-col">
      <div class="card-panel" @click="handleSetLineChartData('shoppings')">
        <div class="card-panel-icon-wrapper icon-indigo">
          <svg-icon icon-class="peoples" class-name="card-panel-icon" />
        </div>
        <div class="card-panel-description">
          <div class="card-panel-text">会员总数</div>
          <count-to :start-val="0" :end-val="info.totalMemberCount" :duration="2000" class="card-panel-num" />
           <div class="card-panel-badge up">
             <i class="el-icon-top"></i> 32%
          </div>
        </div>
      </div>
    </el-col>
  </el-row>
</template>

<script setup>
import CountTo from 'vue3-count-to'

// 接收父组件传递的属性
const props = defineProps({
  info: {
    type: Object,
    default: () => ({
      todayOrderCount: 0,
      todaySales: 0,
      totalProductCount: 0,
      totalMemberCount: 0
    })
  }
})

// 定义事件
const emit = defineEmits(['handleSetLineChartData'])

// 定义方法
const handleSetLineChartData = (type) => {
  emit('handleSetLineChartData', type)
}
</script>

<style lang="scss" scoped>
.panel-group {
  margin-top: 18px;
  .card-panel-col { margin-bottom: 32px; }
  .card-panel {
    height: 120px;
    cursor: pointer;
    font-size: 12px;
    position: relative;
    overflow: hidden;
    color: #666;
    background: #fff;
    border-radius: 8px; // 圆角
    border: none; // 去掉边框，用阴影代替
    box-shadow: 0 4px 12px 0 rgba(0, 0, 0, 0.05); // 默认状态下的轻阴影
    display: flex;
    align-items: center;
    transition: all 0.3s ease;
    &:hover {
      transform: translateY(-5px); // 向上浮动
      box-shadow: 0 10px 25px 0 rgba(0, 0, 0, 0.1); // 阴影加深
      
      // 让图标背景色也亮起来
      .card-panel-icon-wrapper {
        color: #fff;
      }
      .icon-blue { background: #3b82f6; }   // 悬浮时变实心蓝
      .icon-purple { background: #8b5cf6; } // 悬浮时变实心紫
      .icon-cyan { background: #06b6d4; }
      .icon-indigo { background: #6366f1; }
    }
    .card-panel-icon-wrapper { margin: 0 20px; padding: 16px; border-radius: 16px; }
    .card-panel-icon { float: left; font-size: 32px; }
    .icon-blue { color: #3b82f6; background: rgba(59, 130, 246, 0.1); }
    .icon-purple { color: #8b5cf6; background: rgba(139, 92, 246, 0.1); }
    .icon-cyan { color: #06b6d4; background: rgba(6, 182, 212, 0.1); }
    .icon-indigo { color: #6366f1; background: rgba(99, 102, 241, 0.1); }
    .card-panel-description {
      flex: 1; font-weight: bold; margin-right: 20px;
      .card-panel-text { color: #8c9097; font-size: 14px; margin-bottom: 8px; }
      .card-panel-unit { font-size: 16px; color: #1f2937; margin-right: 4px; }
      .card-panel-num { font-size: 28px; color: #1f2937; }
      .card-panel-badge { float: right; font-size: 12px; padding: 2px 6px; border-radius: 4px; margin-top: 8px; }
      .up { color: #10b981; background: rgba(16, 185, 129, 0.1); }
      .down { color: #ef4444; background: rgba(239, 68, 68, 0.1); }
    }
  }
}
</style>