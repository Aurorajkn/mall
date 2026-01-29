<template>
  <div class="footer-wrapper">
    <div class="footer-content">
      <div class="footer-links">
        <div class="link-col">
          <h3 class="col-title">购物指南</h3>
          <a href="javascript:;">购物流程</a>
          <a href="javascript:;">会员介绍</a>
          <a href="javascript:;">生活旅行</a>
          <a href="javascript:;">常见问题</a>
        </div>
        <div class="link-col">
          <h3 class="col-title">配送方式</h3>
          <a href="javascript:;">上门自提</a>
          <a href="javascript:;">211限时达</a>
          <a href="javascript:;">配送服务查询</a>
          <a href="javascript:;">收取标准</a>
        </div>
        <div class="link-col">
          <h3 class="col-title">支付方式</h3>
          <a href="javascript:;">货到付款</a>
          <a href="javascript:;">在线支付</a>
          <a href="javascript:;">分期付款</a>
          <a href="javascript:;">公司转账</a>
        </div>
        <div class="link-col">
          <h3 class="col-title">售后服务</h3>
          <a href="javascript:;">售后政策</a>
          <a href="javascript:;">价格保护</a>
          <a href="javascript:;">退款说明</a>
          <a href="javascript:;">取消订单</a>
        </div>
        
        <div class="link-col contact-col">
          <h3>MALL.</h3>
          <p class="phone">400-618-8888</p>
          <p class="desc">周一至周日 8:00-18:00</p>
          <el-button type="primary" plain round size="small">在线客服</el-button>
        </div>
      </div>

      <div class="copyright">
        <p class="links">关于我们 | 联系我们 | 联系客服 | 合作招商 | 商家帮助 | 营销中心 | 手机商城 | 友情链接 | 销售联盟 | 社区 | 风险监测 | 隐私政策</p>
        <p class="info">Copyright © 2024 Mall商城. All Rights Reserved. 备案号：京ICP备12345678号</p>
      </div>
    </div>
  </div>
</template>

<style lang="scss" scoped>
.footer-wrapper {
  background-color: #2b2e33; /* 深灰背景 */
  color: #999;
  font-size: 14px;
  padding: 60px 0 30px;
  margin-top: 60px; /* 顶开上面的内容 */
  min-width: 1200px;
}

.footer-content {
  width: 1200px;
  margin: 0 auto;
}

.footer-links {
  display: flex;
  justify-content: space-between;
  padding-bottom: 40px;
  border-bottom: 1px solid #3f4348; /* 分割线 */

  .link-col {
    display: flex;
    flex-direction: column;
    
    .col-title {
      font-size: 16px;
      color: #fff;
      font-weight: normal;
      margin-bottom: 20px;
    }

    a {
      color: #8c8c8c;
      margin-bottom: 8px;
      text-decoration: none;
      font-size: 12px;
      transition: color 0.3s;

      &:hover {
        color: #409eff; /* 悬停高亮 */
      }
    }
  }

  .contact-col {
    text-align: right;
    align-items: flex-end;
    
    h3 {
      font-size: 28px;
      font-weight: bold;
      color: #fff;
      margin-bottom: 10px;
      letter-spacing: 2px;
    }
    .phone {
      color: #409eff;
      font-size: 22px;
      font-weight: bold;
      margin: 0 0 5px;
    }
    .desc {
      font-size: 12px;
      margin-bottom: 15px;
    }
  }
}

.copyright {
  padding-top: 30px;
  text-align: center;
  
  .links {
    margin-bottom: 15px;
    color: #666;
  }
  
  .info {
    color: #555;
    font-size: 12px;
  }
}
</style>