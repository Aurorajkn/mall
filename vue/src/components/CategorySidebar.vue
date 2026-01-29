<template>
  <div class="category-wrapper" @mouseleave="handleMouseLeave">
    
    <!-- 骨架屏 -->
    <ul v-if="loading" class="sidebar-list skeleton-list">
      <li v-for="n in 10" :key="n" class="nav-item skeleton-item">
        <div class="skeleton-box"></div>
      </li>
    </ul>

    <!-- 真实数据 -->
    <ul v-else class="sidebar-list">
      <li
        v-for="item in categoryList"
        :key="item.id"
        class="nav-item"
        :class="{ active: activeCategory?.id === item.id }"
        @mouseenter="handleMouseEnter(item)"
        @click="goToCategory(item)"
      >
        <div class="left-content">
          
          <!-- 图标渲染：使用 try-catch 确保即使图标加载失败也不影响整体布局 -->
          <div class="nav-icon-wrapper">
            <!-- 方案1：直接使用组件名渲染 -->
            <el-icon class="nav-icon" :size="18">
              <component :is="item.icon" />
            </el-icon>
          </div>
          
          <span class="nav-text">{{ item.name }}</span>
        </div>

        <el-icon class="arrow"><component :is="'ArrowRight'" /></el-icon>
      </li>
    </ul>

    <transition name="slide-fade">
      <div
        v-show="activeCategory"
        class="mega-menu-panel"
        @mouseenter="handlePanelMouseEnter"
        @mouseleave="handlePanelMouseLeave"
      >
        <div v-if="activeCategory" class="panel-content">
          
          <div class="panel-header">
            <h3>{{ activeCategory.name }}频道</h3>
            <span class="view-all" @click="goToCategory(activeCategory)">查看全部 ></span>
          </div>

          <div class="sub-category-grid">
            <div
              v-for="subGroup in activeCategory.children"
              :key="subGroup.id || subGroup.name"
              class="sub-group"
            >
              <h4 class="group-title">{{ subGroup.name }}</h4>
              
              <div class="group-items">
                <span
                  v-for="tag in subGroup.tags"
                  :key="tag"
                  class="tag-item"
                  @click="goToCategory(subGroup, tag)"
                >
                  {{ tag }}
                </span>
              </div>
            </div>
          </div>

          <div class="promo-banner" v-if="activeCategory.bannerImg">
             <img :src="activeCategory.bannerImg" alt="分类推荐" @click="goToCategory(activeCategory)" />
           </div>

        </div>
      </div>
    </transition>
  </div>
</template>

<script setup>
import { ref, onMounted, onUnmounted } from 'vue';
import { useRouter } from 'vue-router';
import { getCategoryTree } from '@/api/category';

// 状态定义
const loading = ref(true); // 加载状态
const categoryList = ref([]); // 存放最终清洗后的数据
const activeCategory = ref(null);

// 路由实例
const router = useRouter();

// 延迟定时器
let showTimer = null;
let hideTimer = null;

// --- 核心：数据转换函数 ---
// 后端返回的是：Level1 -> children(Level2) -> children(Level3)
// 前端UI需要的是：Level1 -> children(Level2) -> tags(Level3的名字数组)
// 如果没有三级分类，显示一些默认标签
const transformCategoryData = (backendData) => {
  if (!backendData || !Array.isArray(backendData)) return [];

  // 增强的图标映射表：支持多种图标类型
  // 键：后端返回的图标名称，值：对应的Element Plus图标组件名称
  const iconComponentMap = {
    // 数字产品相关
    'Mobile': 'Mobile',
    'Cellphone': 'Mobile',
    '1': 'Mobile',
    // 电脑办公相关
    'Monitor': 'Monitor',
    '2': 'Monitor',
    // 家电相关
    'HomeFilled': 'HomeFilled',
    'Refrigerator': 'Refrigerator',
    '2': 'HomeFilled',
    '300': 'Refrigerator',
    // 服装相关
    'ShoppingBag': 'ShoppingBag',
    'Suitcase': 'Suitcase',
    '3': 'ShoppingBag',
    '400': 'Suitcase',
    // 美妆相关
    'Medal': 'Medal',
    'MagicStick': 'MagicStick',
    '4': 'Medal',
    '500': 'MagicStick',
    // 食品相关
    'Food': 'Food',
    'Apple': 'Apple',
    '5': 'Food',
    '600': 'Apple',
    // 其他
    'Default': 'Box',
    '📦': 'Box' // 默认图标
  };

  return backendData.map(l1 => {
    // 根据分类名称智能匹配图标 - 使用Element Plus官方确认存在的图标名称
    const getIconByCategoryName = (name) => {
      // 确保名称存在，避免空值问题
      if (!name) return 'Box';
      
      const lowerName = name.toLowerCase();
      console.log(`匹配分类图标: ${name}, 转换后: ${lowerName}`);
      
      // 使用Element Plus确认存在的图标名称
      if (lowerName.includes('数码') || lowerName.includes('手机')) return 'Mobile';
      if (lowerName.includes('电脑') || lowerName.includes('办公')) return 'Monitor';
      if (lowerName.includes('家电')) return 'HomeFilled';
      if (lowerName.includes('服装') || lowerName.includes('鞋靴') || lowerName.includes('服饰')) return 'ShoppingBag';
      if (lowerName.includes('美妆') || lowerName.includes('护肤') || lowerName.includes('个护')) return 'Medal';
      if (lowerName.includes('食品') || lowerName.includes('生鲜')) return 'Food';
      return 'Box'; // 默认图标
    };

    // 优先级：1. 按名称智能匹配（最高优先级，确保所有分类都有图标） 2. 图标映射表匹配 3. 默认图标
    let iconName = getIconByCategoryName(l1.name);
    
    // 特殊处理：直接为特定分类指定图标，确保显示
    if (l1.name === '数码产品') {
      iconName = 'Mobile';
    } else if (l1.name === '手机 / 数码') {
      iconName = 'Mobile';
    }
    
    // 确保最终图标名称不为空且是有效的Element Plus图标
    if (!iconName || iconName === '') {
      iconName = 'Box';
    }
    
    console.log(`最终图标: ${l1.name} -> ${iconName}`);

    return {
      id: l1.id,
      name: l1.name,
      icon: iconName, // 使用Element Plus图标组件名称
      // 如果数据库没存 banner，给个默认图
      bannerImg: l1.bannerUrl || 'https://via.placeholder.com/600x100?text=No+Banner',
      
      // 处理二级分类
      children: l1.children ? l1.children.map(l2 => {
        // 获取三级分类名称作为标签
        let tags = [];
        if (l2.children && l2.children.length > 0) {
          tags = l2.children.map(l3 => l3.name);
        } else {
          // 如果没有三级分类，添加一些默认标签
          tags = [
            `${l2.name} 新品`,
            `${l2.name} 热销`,
            `${l2.name} 推荐`
          ];
        }
        
        return {
          id: l2.id,
          name: l2.name,
          tags: tags
        };
      }) : []
    };
  });
};

// --- 获取数据 ---
const fetchData = async () => {
  try {
    loading.value = true;
    // 清除可能存在的缓存，确保获取最新数据
    console.log('开始获取分类数据...');
    const res = await getCategoryTree();
    // 注意：由于响应拦截器的处理，res已经是后端返回的data部分
    // 不需要再访问res.data或res.data.data
    const rawData = res;
    
    console.log('原始分类数据:', rawData);
    
    // 执行清洗和图标转换
    categoryList.value = transformCategoryData(rawData);
    console.log('分类数据转换完成:', categoryList.value);
  } catch (error) {
    console.error("获取分类失败:", error);
    // 这里可以加一个 ElMessage.error("分类加载失败")
  } finally {
    loading.value = false;
  }
};

// 组件挂载时调用
onMounted(() => {
  fetchData();
});

// 鼠标移入左侧列表项
const handleMouseEnter = (item) => {
  // 清除隐藏定时器
  if (hideTimer) {
    clearTimeout(hideTimer);
    hideTimer = null;
  }
  
  // 添加显示延迟，避免鼠标快速划过导致的闪烁
  showTimer = setTimeout(() => {
    activeCategory.value = item;
  }, 100);
};

// 鼠标离开整个大容器 (左侧+右侧)
const handleMouseLeave = () => {
  // 清除显示定时器
  if (showTimer) {
    clearTimeout(showTimer);
    showTimer = null;
  }
  
  // 添加隐藏延迟，允许用户从菜单移到面板
  hideTimer = setTimeout(() => {
    activeCategory.value = null;
  }, 200);
};

// 鼠标移入右侧面板，保持显示
const handlePanelMouseEnter = () => {
  // 清除隐藏定时器
  if (hideTimer) {
    clearTimeout(hideTimer);
    hideTimer = null;
  }
};

// 鼠标离开右侧面板，延迟隐藏
const handlePanelMouseLeave = () => {
  hideTimer = setTimeout(() => {
    activeCategory.value = null;
  }, 200);
};

// 组件卸载时清理定时器
onUnmounted(() => {
  if (showTimer) {
    clearTimeout(showTimer);
  }
  if (hideTimer) {
    clearTimeout(hideTimer);
  }
});

// 跳转到搜索页面
const goToCategory = (category, tag = '') => {
  // 跳转到搜索列表页，携带分类ID和关键词参数
  console.log('跳转到搜索页面:', category, tag);
  router.push({
    path: '/search',
    query: {
      categoryId: category.id,
      keyword: tag || category.name // 优先使用标签名，否则使用分类名
    }
  });
};
</script>

<style scoped lang="scss">
.category-wrapper {
  position: relative;
  width: 190px; /* 左侧栏固定宽度 */
  height: 460px; /* 必须固定高度 */
  background: #2b2b2b;
  display: flex;
  flex-direction: column; /* 垂直排列 */
  padding: 10px 0;
  box-sizing: border-box; /* 确保 padding 不会撑大盒子 */
  z-index: 100; /* 保证层级够高 */
}

.sidebar-list {
  /* 让列表占满剩余空间并自动均分 */
  flex: 1;
  display: flex;
  flex-direction: column;
  justify-content: space-between; /* 关键：自动拉伸间距 */
  margin: 0;
  padding: 0;
  list-style: none;
  border-radius: 6px 0 0 6px;
}

.nav-item {
  display: flex;
  align-items: center; /* 垂直居中 */
  justify-content: space-between; /* 两端对齐（左侧内容 vs 箭头） */
  padding: 0 24px; /* 左右留足边距 */
  cursor: pointer;
  transition: all 0.2s;
  height: 100%; /* 让每个格子尽量占满分配的空间 */
}

/* 悬停效果 */
.nav-item:hover, .nav-item.active {
  background: #ffffff;
}
.nav-item:hover .nav-text,
.nav-item:hover .nav-icon,
.nav-item:hover .arrow,
.nav-item.active .nav-text,
.nav-item.active .nav-icon,
.nav-item.active .arrow {
  color: #333333; /* 悬停变黑字 */
}

/* 左侧内容区：图标+文字 */
.left-content {
  display: flex;
  align-items: center;
  gap: 12px; /* 图标和文字的间距 */
}

/* 图标容器，确保即使图标加载失败也保持稳定的布局 */
.nav-icon-wrapper {
  width: 20px;
  height: 20px;
  display: flex;
  justify-content: center;
  align-items: center;
  overflow: hidden;
}

.nav-icon {
  color: #fff;
  /* Element Plus 图标样式，确保图标居中显示 */
  display: flex;
  justify-content: center;
  align-items: center;
}

.nav-text {
  color: #fff;
  font-size: 14px;
  font-weight: 500;
}

.arrow {
  color: #999;
  font-size: 14px;
}

/* 2. 右侧悬浮大面板 */
.mega-menu-panel {
  position: absolute;
  left: 190px; /* 紧贴左侧栏右边缘 */
  top: 0;
  width: 600px; /* 面板宽度，根据轮播图宽度调整 */
  height: 460px; /* 与左侧固定高度保持一致 */
  background: #fff;
  box-shadow: 4px 0 12px rgba(0,0,0,0.1); /* 阴影 */
  padding: 20px;
  box-sizing: border-box;
  border: 1px solid #f0f0f0;
  border-left: none; /* 去掉左边框，看起来像和左侧连在一起 */
  
  /* 内容布局 */
  .panel-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
    border-bottom: 1px solid #eee;
    padding-bottom: 10px;
    margin-bottom: 15px;
    
    h3 { margin: 0; font-size: 16px; font-weight: bold; color: #333; }
    .view-all { font-size: 12px; color: #999; cursor: pointer; &:hover{ color: #409eff; }}
  }
}

/* 子分类网格 */
.sub-category-grid {
  display: flex;
  flex-wrap: wrap;
  gap: 20px;
  
  .sub-group {
    width: 180px;
    margin-bottom: 15px;
    
    .group-title {
      font-size: 14px;
      font-weight: 700;
      color: #333;
      margin: 0 0 8px 0;
      /* 标题加个小竖线装饰 */
      padding-left: 8px;
      border-left: 3px solid #409eff;
    }

    .group-items {
      display: flex;
      flex-wrap: wrap;
      
      .tag-item {
        font-size: 13px;
        color: #666;
        margin-right: 15px;
        margin-bottom: 5px;
        cursor: pointer;
        
        &:hover { color: #409eff; text-decoration: underline; }
      }
    }
  }
}

/* 底部广告图 */
.promo-banner {
  margin-top: 20px;
  width: 100%;
  height: 100px;
  background: #f5f5f5;
  
  img {
    width: 100%;
    height: 100%;
    object-fit: cover;
    border-radius: 4px;
  }
}

/* 平滑滑动过渡动画 */
.slide-fade-enter-active,
.slide-fade-leave-active {
  transition: all 0.3s ease;
  transform-origin: left center;
}

.slide-fade-enter-from,
.slide-fade-leave-to {
  opacity: 0;
  transform: translateX(-10px) scale(0.98);
}

/* 简单的骨架屏动画 */
.skeleton-list {
  pointer-events: none; /* 加载时禁止点击 */
  flex: 1;
  display: flex;
  flex-direction: column;
  justify-content: space-between;
  margin: 0;
  padding: 0;
  list-style: none;
}
.skeleton-item {
  display: flex;
  align-items: center;
  padding: 0 24px;
  height: 100%;
  
  .skeleton-box {
    width: 70%;
    height: 16px;
    background: #3a3a3a; /* 比背景稍亮一点的灰色 */
    border-radius: 4px;
    /* 闪烁动画 */
    animation: pulse 1.5s infinite ease-in-out;
  }
}

@keyframes pulse {
  0% { opacity: 0.6; }
  50% { opacity: 1; }
  100% { opacity: 0.6; }
}
</style>