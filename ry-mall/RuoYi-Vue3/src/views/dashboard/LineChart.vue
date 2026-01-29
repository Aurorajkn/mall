<template>
  <div class="chart-container">
    <div ref="chartRef" class="chart" :style="{ height: height }"></div>
  </div>
</template>

<script>
import * as echarts from 'echarts'

export default {
  name: 'LineChart',
  props: {
    chartData: {
      type: Object,
      default: () => ({
        expectedData: [],
        actualData: []
      })
    },
    height: {
      type: String,
      default: '400px'
    }
  },
  data() {
    return {
      chart: null,
      days: []
    }
  },
  mounted() {
    this.initDays()
    this.initChart()
    window.addEventListener('resize', this.resizeChart)
  },
  beforeUnmount() {
    window.removeEventListener('resize', this.resizeChart)
    if (this.chart) {
      this.chart.dispose()
    }
  },
  methods: {
    initDays() {
      // 生成近7天的日期
      const today = new Date()
      for (let i = 6; i >= 0; i--) {
        const date = new Date(today)
        date.setDate(today.getDate() - i)
        this.days.push(date.getMonth() + 1 + '/' + date.getDate())
      }
    },
    initChart() {
      this.chart = echarts.init(this.$refs.chartRef)
      // 确保数据是普通数组，不是Proxy对象
      const actualData = Array.from(this.chartData.actualData || [])
      const expectedData = this.chartData.expectedData && this.chartData.expectedData.length > 0 ? Array.from(this.chartData.expectedData) : new Array(this.days.length).fill(0)
      
      const option = {
        backgroundColor: '#fff', // 背景纯白
        tooltip: {
          trigger: 'axis',
          backgroundColor: 'rgba(255, 255, 255, 0.9)', // 悬浮框背景
          padding: [10, 15],
          textStyle: {
            color: '#1F2937',
            fontSize: 14
          },
          extraCssText: 'box-shadow: 0 4px 20px rgba(0, 0, 0, 0.1); border-radius: 8px;' // 悬浮框阴影
        },
        grid: {
          left: 20,
          right: 20,
          bottom: 20,
          top: 40,
          containLabel: true
        },
        xAxis: {
          type: 'category',
          boundaryGap: false,
          data: this.days,
          axisTick: { show: false },
          axisLine: {
            lineStyle: { color: '#E5E7EB' } // 坐标轴颜色变淡
          },
          axisLabel: {
            color: '#6B7280', // 字体灰色
            margin: 20 // 标签距离轴线的距离
          }
        },
        yAxis: {
          type: 'value',
          axisLabel: {
            formatter: '¥{value}',
            color: '#6B7280'
          },
          axisTick: { show: false },
          axisLine: { show: false }, // 隐藏Y轴线
          splitLine: {
            lineStyle: {
              color: '#F3F4F6', // 网格线非常淡
              type: 'dashed'    // 虚线网格
            }
          }
        },
        series: [
          {
            name: '预期销售额',
            type: 'line',
            data: expectedData,
            lineStyle: {
              color: '#909399',
              type: 'dashed'
            },
            itemStyle: {
              color: '#909399'
            },
            areaStyle: {
              color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
                {
                  offset: 0,
                  color: 'rgba(144, 147, 153, 0.2)'
                },
                {
                  offset: 1,
                  color: 'rgba(144, 147, 153, 0)'
                }
              ])
            }
          },
          {
            name: '实际销售额',
            smooth: true, // 圆滑曲线
            type: 'line',
            itemStyle: {
              normal: {
                color: '#3B82F6', // 核心主色：亮蓝
                borderWidth: 2,
                borderColor: '#3B82F6'
              }
            },
            lineStyle: {
              width: 3, // 线条加粗
              shadowColor: 'rgba(59, 130, 246, 0.3)', // 线条发光
              shadowBlur: 10,
              shadowOffsetY: 8
            },
            // 【核心代码】区域渐变填充
            areaStyle: {
              normal: {
                color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [{
                  offset: 0,
                  color: 'rgba(59, 130, 246, 0.2)' // 顶部颜色（有透明度）
                }, {
                  offset: 1,
                  color: 'rgba(59, 130, 246, 0)'   // 底部完全透明
                }])
              }
            },
            data: actualData,
            animationDuration: 2800,
            animationEasing: 'quadraticOut'
          }
        ]
      }
      this.chart.setOption(option)
    },
    resizeChart() {
      if (this.chart) {
        this.chart.resize()
      }
    }
  },
  watch: {
    chartData: {
      handler() {
        if (this.chart) {
          // 确保数据是普通数组，不是Proxy对象
          const actualData = Array.from(this.chartData.actualData || [])
          const expectedData = this.chartData.expectedData && this.chartData.expectedData.length > 0 ? Array.from(this.chartData.expectedData) : new Array(this.days.length).fill(0)
          
          // 重新设置完整的option对象，确保series的所有属性都被正确设置
          const option = {
            series: [
              {
                name: '预期销售额',
                type: 'line',
                data: expectedData,
                lineStyle: {
                  color: '#909399',
                  type: 'dashed'
                },
                itemStyle: {
                  color: '#909399'
                },
                areaStyle: {
                  color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
                    {
                      offset: 0,
                      color: 'rgba(144, 147, 153, 0.2)'
                    },
                    {
                      offset: 1,
                      color: 'rgba(144, 147, 153, 0)'
                    }
                  ])
                }
              },
              {
                name: '实际销售额',
                smooth: true,
                type: 'line',
                itemStyle: {
                  normal: {
                    color: '#3B82F6',
                    borderWidth: 2,
                    borderColor: '#3B82F6'
                  }
                },
                lineStyle: {
                  width: 3,
                  shadowColor: 'rgba(59, 130, 246, 0.3)',
                  shadowBlur: 10,
                  shadowOffsetY: 8
                },
                areaStyle: {
                  normal: {
                    color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [{
                      offset: 0,
                      color: 'rgba(59, 130, 246, 0.2)'
                    }, {
                      offset: 1,
                      color: 'rgba(59, 130, 246, 0)'
                    }])
                  }
                },
                data: actualData,
                animationDuration: 2800,
                animationEasing: 'quadraticOut'
              }
            ]
          }
          
          this.chart.setOption(option)
        }
      },
      deep: true
    }
  }
}
</script>

<style lang="scss" scoped>
.chart-container {
  margin-bottom: 20px;
}

.chart-card {
  .chart {
    height: 400px;
  }
}
</style>