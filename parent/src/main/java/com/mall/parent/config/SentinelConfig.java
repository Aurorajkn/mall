package com.mall.parent.config;

import com.alibaba.csp.sentinel.annotation.aspectj.SentinelResourceAspect;
import com.alibaba.csp.sentinel.slots.block.BlockException;
import com.alibaba.csp.sentinel.slots.block.RuleConstant;
import com.alibaba.csp.sentinel.slots.block.flow.FlowRule;
import com.alibaba.csp.sentinel.slots.block.flow.FlowRuleManager;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import javax.annotation.PostConstruct;
import java.util.ArrayList;
import java.util.List;

/**
 * Sentinel配置类
 */
@Configuration
public class SentinelConfig {

    /**
     * 注册SentinelResourceAspect，用于支持@SentinelResource注解
     */
    @Bean
    public SentinelResourceAspect sentinelResourceAspect() {
        return new SentinelResourceAspect();
    }

    /**
     * 初始化Sentinel规则
     */
    @PostConstruct
    public void initRules() {
        List<FlowRule> rules = new ArrayList<>();
        
        // 为订单相关接口配置流控规则
        FlowRule orderRule = new FlowRule();
        orderRule.setResource("orderResource");
        orderRule.setGrade(RuleConstant.FLOW_GRADE_QPS);
        orderRule.setCount(20); // QPS限流为20
        orderRule.setLimitApp("default");
        rules.add(orderRule);
        
        // 为商品相关接口配置流控规则
        FlowRule productRule = new FlowRule();
        productRule.setResource("productResource");
        productRule.setGrade(RuleConstant.FLOW_GRADE_QPS);
        productRule.setCount(30); // QPS限流为30
        productRule.setLimitApp("default");
        rules.add(productRule);
        
        // 加载规则
        FlowRuleManager.loadRules(rules);
    }

    /**
     * 默认的限流处理方法
     */
    public static String defaultBlockHandler(BlockException ex) {
        return "系统繁忙，请稍后再试";
    }

    /**
     * 默认的降级处理方法
     */
    public static String defaultFallback() {
        return "服务暂时不可用，请稍后再试";
    }
}
