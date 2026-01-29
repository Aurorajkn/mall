<template>
  <div class="dashboard-editor-container">
    
    <panel-group :info="panelGroupData" @handleSetLineChartData="handleSetLineChartData" />

    <div class="chart-container">
       <div class="chart-header">
           <div class="chart-title">近七天销售趋势</div>
           <div class="chart-actions">
             <el-button type="primary" size="mini" icon="el-icon-magic-stick" @click="handleAiAnalysis" :loading="aiLoading">
               AI 智能诊断
             </el-button>
             <div class="time-filter">
               <span class="active">本周</span>
               <span>本月</span>
               <span>全年</span>
             </div>
             <el-date-picker
               size="mini"
               type="daterange"
               range-separator="-"
               start-placeholder="开始"
               end-placeholder="结束"
               style="width: 200px; margin-left: 10px;">
             </el-date-picker>
           </div>
       </div>
       <line-chart :chart-data="lineChartData" height="380px" />
    </div>

    <div class="hot-products-container">
      <el-card shadow="hover" class="box-card-component">
        <div slot="header" class="box-card-header">
          <span class="header-title">🔥 热销商品榜 Top 5</span>
        </div>
        
        <div class="ranking-list">
          <div v-for="(item, index) in hotProducts" :key="index" class="ranking-item">
            <div class="rank-num" :class="'rank-' + (index + 1)">{{ index + 1 }}</div>
            
            <div class="rank-info">
              <div class="rank-name">{{ item.name }}</div>
              <div class="rank-progress">
                 <el-progress :percentage="item.percentage" :color="getRankColor(index)" :show-text="false" :stroke-width="6"></el-progress>
              </div>
            </div>
            
            <div class="rank-price">
              ¥{{ item.price }}
              <span class="rank-sales">销量 {{ item.sales }}</span>
            </div>
          </div>
        </div>
      </el-card>
    </div>

    <!-- AI 诊断对话框 -->
    <el-dialog title="📊 运营数据 AI 诊断报告" :visible.sync="aiDialogVisible" width="50%">
      <div v-html="aiReport" style="line-height: 1.8; font-size: 15px;"></div>
    </el-dialog>

    </div>
</template>

<script>
import { ref, onMounted, onUnmounted } from 'vue'
import PanelGroup from './PanelGroup.vue'
import LineChart from './LineChart.vue'
import { getDashboardData } from '@/api/home'
import request from '@/utils/request'

export default {
  name: 'Dashboard',
  components: {
    PanelGroup,
    LineChart
  },
  setup() {
    const currentChartType = ref('newVisitis')
    const statType = ref('week')
    const currentDate = ref('')
    
    // 1. 定义一个变量存定时器
    const timer = ref(null)
    
    // 首页数据
    const panelGroupData = ref({
      todayOrderCount: 0,
      todaySales: 0,
      totalProductCount: 0,
      totalMemberCount: 0
    })
    
    // 近7天销售额数据
    const lineChartData = ref({
      expectedData: [],
      actualData: []
    })
    
    // 热销商品数据
    const hotProducts = ref([
      { name: '华为 Mate 60 Pro', price: '6999', sales: 256, revenue: 153600, percentage: 90 },
      { name: 'iPhone 15 Pro Max', price: '9999', sales: 198, revenue: 178200, percentage: 80 },
      { name: '小米 14 Pro', price: '4999', sales: 189, revenue: 85050, percentage: 70 },
      { name: 'Sony WH-1000XM5', price: '2299', sales: 155, revenue: 356345, percentage: 45 },
      { name: '大疆 Mini 4 Pro', price: '4788', sales: 120, revenue: 574560, percentage: 30 }
    ])
    
    // AI 诊断相关状态
    const aiLoading = ref(false)
    const aiDialogVisible = ref(false)
    const aiReport = ref('')

    // 获取排名颜色
    const getRankColor = (index) => {
      // 前三名给不同颜色，后面统一蓝色
      const colors = ['#f59e0b', '#94a3b8', '#b45309'] // 金、银、铜色值
      return colors[index] || '#3b82f6'
    }
    
    // AI 智能诊断
    const handleAiAnalysis = async () => {
      aiLoading.value = true;
      
      try {
        // 1. 准备数据
        const reportData = {
          summary: panelGroupData.value, // 今日订单、销售额等
          trend: {
            actualData: lineChartData.value.actualData
          },
          hotProducts: hotProducts.value
        };
        
        // 2. 构造提示词 (Prompt)
        const prompt = `你是高级数据分析师。请根据以下电商后台数据进行分析：
${JSON.stringify(reportData)}

请输出：
1. 📊 **数据概览**：简要总结今日表现。
2. 📈 **趋势分析**：根据近7天趋势指出增长点或下滑风险。
3. 🔥 **热销分析**：分析热销商品的特点和趋势。
4. 💡 **运营建议**：给出3条具体的改进措施。

请使用HTML格式输出，重点文字加粗。`;

        // 3. 调用 AI 接口
        const response = await request({
          url: '/manage/ai/chat',
          method: 'post',
          headers: {
            isToken: false
          },
          data: { question: prompt }
        });

        // 4. 处理 AI 回复
        aiReport.value = response.data.replace(/\n/g, '<br>'); // 简单格式化
        aiDialogVisible.value = true;
      } catch (error) {
        console.error('AI 分析失败:', error);
        // 可以添加错误提示
      } finally {
        aiLoading.value = false;
      }
    }
    
    // 设置当前日期
    const formatDate = () => {
      const date = new Date()
      const year = date.getFullYear()
      const month = String(date.getMonth() + 1).padStart(2, '0')
      const day = String(date.getDate()).padStart(2, '0')
      const weekdays = ['星期日', '星期一', '星期二', '星期三', '星期四', '星期五', '星期六']
      const weekday = weekdays[date.getDay()]
      return `${year}年${month}月${day}日 ${weekday}`
    }
    
    // 切换图表数据
    const handleSetLineChartData = (type) => {
      currentChartType.value = type
    }
    
    // 获取首页数据
    const fetchData = async () => {
      console.log('开始获取首页数据')
      try {
        const response = await getDashboardData()
        console.log('获取到的首页数据:', response)
        
        // 正确获取data对象
        const data = response.data || {}
        console.log('data对象内容:', data)
        console.log('totalProductCount:', data.totalProductCount)
        console.log('totalMemberCount:', data.totalMemberCount)
        
        // 4. 更新数据
        // Vue 监听到 endVal 变化，会自动触发 count-to 的滚动动画
        panelGroupData.value = {
          todayOrderCount: data.todayOrderCount || 0,
          todaySales: data.todaySales || 0,
          totalProductCount: data.totalProductCount || 0,
          totalMemberCount: data.totalMemberCount || 0
        }
        console.log('panelGroupData.value:', panelGroupData.value)
        
        // 更新折线图数据
        lineChartData.value.actualData = data.salesList || []
        console.log('lineChartData.value.actualData:', lineChartData.value.actualData)
        
        // 这里可以添加expectedData的逻辑，如果需要的话
        // lineChartData.value.expectedData = [...]
      } catch (error) {
        console.error('获取首页数据失败:', error)
      }
    }
    
    // 2. 页面挂载时：启动“发动机”
    onMounted(() => {
      currentDate.value = formatDate()
      fetchData() // 进页面立刻查一次，避免空白
      
      // 每 5000 毫秒 (5秒) 刷新一次数据
      timer.value = setInterval(() => {
        fetchData()
        // 你可以在控制台看看效果
        console.log("数据已更新: " + new Date().getSeconds())
      }, 5000)
    })
    
    // 3. 页面销毁前：熄火 (一定要做！)
    onUnmounted(() => {
      if (timer.value) {
        clearInterval(timer.value)
        timer.value = null
      }
    })
    
    return {
      currentDate,
      statType,
      lineChartData,
      hotProducts,
      handleSetLineChartData,
      panelGroupData,
      getRankColor,
      // AI 相关
      aiLoading,
      aiDialogVisible,
      aiReport,
      handleAiAnalysis
    }
  }
}
</script>

<style lang="scss" scoped>
/* 全局数字优化 */
.card-panel-num, .rank-price {
  /* DIN 字体是工业标准的数字字体，如果没有则回退 */
  font-family: "DIN", "DIN Pro", "Roboto", "Helvetica Neue", sans-serif;
  letter-spacing: 1px; /* 稍微拉开一点间距，更透气 */
}

/* 让整个 Dashboard 区域背景变成非常淡的灰蓝色，而不是死板的灰色 */
.dashboard-editor-container {
  padding: 24px;
  background-color: #f5f7fa; // 这种灰底能衬托出白色卡片的高级感
  position: relative;
  min-height: 100vh;
}

.chart-container {
  background-color: #fff;
  padding: 20px;
  margin-top: 24px;
  border-radius: 8px; /* 圆角 */
  box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.05); /* 柔和阴影 */
}

/* 新增样式 */
.chart-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding-bottom: 20px;
  border-bottom: 1px solid #f1f2f5; /* 标题下方的分割线 */
  margin-bottom: 20px;
}

.chart-title {
  font-size: 18px;
  font-weight: 600;
  color: #1f2d3d;
  display: flex;
  align-items: center;
  
  /* 左侧蓝色装饰条 */
  &::before {
    content: '';
    display: inline-block;
    width: 4px;
    height: 18px;
    background: #3B82F6; /* 亮蓝色 */
    margin-right: 12px;
    border-radius: 2px;
  }
}

.chart-actions {
  display: flex;
  align-items: center;
  
  .time-filter {
    background: #f3f4f6;
    padding: 4px;
    border-radius: 6px;
    display: flex;
    margin-right: 10px;
    
    span {
      padding: 4px 12px;
      font-size: 12px;
      color: #6b7280;
      cursor: pointer;
      border-radius: 4px;
      transition: all 0.3s;
      
      &.active {
        background: #fff;
        color: #3b82f6;
        font-weight: 600;
        box-shadow: 0 1px 2px rgba(0,0,0,0.05);
      }
      &:hover:not(.active) {
        color: #3b82f6;
      }
    }
  }
}

.hot-products-container {
  margin-top: 24px;
}

.box-card-component {
  border-radius: 8px;
  .box-card-header {
    padding: 12px 16px;
    .header-title {
      font-size: 16px;
      font-weight: bold;
      color: #1f2937;
    }
  }
}

.ranking-list {
  padding: 10px 0;
}

.ranking-item {
  display: flex;
  align-items: center;
  margin-bottom: 24px;
  &:last-child { margin-bottom: 0; }
  
  /* 序号球样式 */
  .rank-num {
    width: 28px;
    height: 28px;
    line-height: 28px;
    text-align: center;
    border-radius: 50%;
    background: #f3f4f6;
    color: #6b7280;
    font-weight: bold;
    margin-right: 15px;
    font-size: 14px;
    
    /* 金牌 */
    &.rank-1 { background: #fffbeb; color: #f59e0b; border: 1px solid #fcd34d; }
    /* 银牌 */
    &.rank-2 { background: #f8fafc; color: #64748b; border: 1px solid #cbd5e1; }
    /* 铜牌 */
    &.rank-3 { background: #fff7ed; color: #b45309; border: 1px solid #fdba74; }
  }
  
  .rank-info {
    flex: 1;
    margin-right: 20px;
    .rank-name {
      font-size: 14px;
      color: #374151;
      margin-bottom: 6px;
      font-weight: 500;
    }
  }
  
  .rank-price {
    text-align: right;
    font-weight: bold;
    color: #1f2937;
    font-family: 'DIN Alternate', 'Helvetica Neue', sans-serif; /* 数字专用字体 */
    
    .rank-sales {
      display: block;
      font-size: 12px;
      color: #9ca3af;
      font-weight: normal;
      margin-top: 2px;
    }
  }
}
</style>