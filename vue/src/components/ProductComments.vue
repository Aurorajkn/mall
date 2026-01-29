<template>
  <div class="comments-container">
    <div class="section-title">商品评价 ({{ total }})</div>

    <div class="review-dashboard">
      <div class="rate-score">
        <div class="score">{{ averageScore }}</div>
        <el-rate
          v-model="averageScore"
          disabled
          show-score
          text-color="#ff9900"
          score-template="{value} 分"
        />
        <div class="rate-text">综合推荐指数</div>
      </div>
      
      <div class="rate-tags">
        <div class="tag-title">大家都在说：</div>
        <div class="tags-group">
          <span
            v-for="(tag, index) in tags"
            :key="index"
            class="review-tag"
            :class="{ active: currentTag === tag.name }"
            @click="currentTag = tag.name"
          >
            {{ tag.name }} ({{ tag.count }})
          </span>
        </div>
      </div>
    </div>

    <div class="filter-bar">
      <el-radio-group v-model="filterType" size="small">
        <el-radio-button label="all">全部评价</el-radio-button>
        <el-radio-button label="pic">有图评价</el-radio-button>
        <el-radio-button label="good">好评</el-radio-button>
        <el-radio-button label="bad">差评</el-radio-button>
      </el-radio-group>
    </div>

    <div class="comment-list" v-loading="loading">
      <div class="comment-item" v-for="item in commentList" :key="item.id">
        <div class="user-info">
          <div class="avatar-box">
            <el-avatar :size="40" :src="item.avatar" />
            <div class="user-meta">
              <span class="username">{{ item.username }}</span>
              <el-rate v-model="item.score" disabled size="small" />
            </div>
          </div>
          <span class="time">{{ item.createTime }}</span>
        </div>

        <div class="content-text">
          {{ item.content }}
        </div>

        <div class="content-imgs" v-if="item.images && item.images.length">
          <el-image
            v-for="(img, idx) in item.images"
            :key="idx"
            :src="cleanImageUrl(img)"
            :preview-src-list="item.images.map(cleanImageUrl)"
            :initial-index="idx"
            fit="cover"
            class="review-img"
            loading="lazy"
          >
            <template #placeholder>
              <div class="img-slot">Loading...</div>
            </template>
            <template #error>
              <div class="img-slot error">暂无图片</div>
            </template>
          </el-image>
        </div>

        <div class="item-footer">
          <span class="sku-info">颜色：{{ item.skuColor }} ； 版本：{{ item.skuVer }}</span>
          <div class="actions">
            <span class="btn">👍 {{ item.likes || '点赞' }}</span>
            <span class="btn">💬 回复</span>
          </div>
        </div>

        <div class="merchant-reply" v-if="item.reply">
          <span class="label">商家回复：</span>
          <span class="text">{{ item.reply }}</span>
        </div>
      </div>
    </div>

    <div class="pagination-box">
      <el-pagination background layout="prev, pager, next" :total="total" />
    </div>
  </div>
</template>

<script setup>
import { ref, computed } from 'vue'

// 清理图片URL的辅助函数
const cleanImageUrl = (url) => {
  if (!url) return ''
  // 去除字符串前后的空格、引号、反引号等特殊字符
  return url.trim().replace(/^['`"]|['`"]$/g, '')
}

const loading = ref(false)
const total = ref(128)
const averageScore = ref(4.8)
const currentTag = ref('全部')
const filterType = ref('all')

// 模拟标签数据
const tags = ref([
  { name: '全部', count: 128 },
  { name: '质量很好', count: 88 },
  { name: '物流超快', count: 45 },
  { name: '颜色好看', count: 32 },
  { name: '性价比高', count: 20 },
  { name: '包装精美', count: 15 },
])

// 模拟评论数据
const commentList = ref([
  {
    id: 1,
    username: 'j***9 (匿名)',
    avatar: 'https://cube.elemecdn.com/0/88/03b0d39583f48206768a7534e55bcpng.png',
    score: 5,
    createTime: '2024-01-15 14:30',
    content: '手机质感非常棒，钛金属颜色很高级，运行速度飞快。拍照效果提升明显，尤其是夜景模式。电池续航也比上一代强多了，非常满意的一次购物！',
    skuColor: '原色钛金属',
    skuVer: '512GB',
    likes: 12,
    images: [
      'https://img14.360buyimg.com/n0/jfs/t1/156906/18/41270/66426/6656e4c0F54c3046f/c28e85496660634c.jpg',
      'https://img10.360buyimg.com/n0/jfs/t1/186067/6/32779/53874/640989adF9f935395/36b8095c52402179.jpg'
    ],
    reply: '感谢您对我们产品的支持，祝您使用愉快！'
  },
  {
    id: 2,
    username: '张***三',
    avatar: '',
    score: 4,
    createTime: '2024-01-12 09:15',
    content: '发货速度很快，第二天就到了。包装完好无损。机器全新未拆封，查了序列号是正品。就是送的手机壳稍微有点厚，其他都完美。',
    skuColor: '白色',
    skuVer: '256GB',
    likes: 5,
    images: [], // 无图测试
    reply: null
  }
])
</script>

<style lang="scss" scoped>
.comments-container {
  background: #fff;
  padding: 30px;
  border-radius: 8px;
  margin-top: 20px;
}

.section-title {
  font-size: 18px;
  font-weight: bold;
  margin-bottom: 20px;
  padding-left: 10px;
  border-left: 4px solid #409eff;
}

/* 1. 概览仪表盘 */
.review-dashboard {
  display: flex;
  background: #fcfcfc;
  padding: 20px;
  border: 1px solid #eee;
  border-radius: 6px;
  margin-bottom: 20px;

  .rate-score {
    width: 150px;
    text-align: center;
    border-right: 1px solid #eee;
    padding-right: 20px;

    .score { font-size: 36px; color: #e4393c; font-weight: bold; line-height: 1; margin-bottom: 5px; }
    .rate-text { color: #999; font-size: 12px; margin-top: 5px; }
  }

  .rate-tags {
    flex: 1;
    padding-left: 30px;
    
    .tag-title { font-size: 13px; color: #666; margin-bottom: 10px; }
    
    .tags-group {
      display: flex;
      flex-wrap: wrap;
      gap: 10px;
      
      .review-tag {
        display: inline-block;
        padding: 6px 15px;
        background: #fff;
        border: 1px solid #e0e0e0;
        border-radius: 16px;
        font-size: 12px;
        color: #666;
        cursor: pointer;
        transition: all 0.2s;
        
        &:hover { color: #409eff; border-color: #409eff; }
        
        &.active {
          background: #e6f7ff; /* 浅蓝背景 */
          color: #409eff;
          border-color: #409eff;
          font-weight: bold;
        }
      }
    }
  }
}

.filter-bar {
  margin-bottom: 20px;
  border-bottom: 1px solid #eee;
  padding-bottom: 15px;
}

/* 2. 评论列表 */
.comment-item {
  border-bottom: 1px solid #f5f5f5;
  padding: 25px 0;
  
  &:last-child { border-bottom: none; }
  
  .user-info {
    display: flex;
    justify-content: space-between;
    align-items: center;
    margin-bottom: 15px;
    
    .avatar-box {
      display: flex;
      align-items: center;
      gap: 10px;
      .username { font-size: 14px; color: #333; font-weight: bold; }
    }
    
    .time { color: #999; font-size: 12px; }
  }
  
  .content-text {
    font-size: 14px;
    line-height: 1.6;
    color: #333;
    margin-bottom: 15px;
    white-space: pre-wrap; /* 保留换行 */
  }
  
  .content-imgs {
    display: flex;
    gap: 10px;
    margin-bottom: 15px;
    
    .review-img {
      width: 100px;
      height: 100px;
      border-radius: 4px;
      border: 1px solid #eee;
      cursor: zoom-in;
    }
  }
  
  .item-footer {
    display: flex;
    justify-content: space-between;
    font-size: 12px;
    color: #999;
    
    .actions {
      display: flex;
      gap: 15px;
      .btn { cursor: pointer; &:hover { color: #409eff; } display: flex; align-items: center; gap: 4px; }
    }
  }

  .merchant-reply {
    background: #f5f7fa;
    padding: 12px;
    border-radius: 4px;
    margin-top: 15px;
    font-size: 13px;
    line-height: 1.5;
    
    .label { color: #e4393c; font-weight: bold; }
    .text { color: #666; }
  }
}

.pagination-box {
  text-align: right;
  margin-top: 30px;
}
</style>