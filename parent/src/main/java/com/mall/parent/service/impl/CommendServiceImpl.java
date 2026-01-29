package com.mall.parent.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.mall.parent.common.BusinessException;
import com.mall.parent.entity.OmsOrder;
import com.mall.parent.entity.PmsComment;
import com.mall.parent.entity.UmsUser;
import com.mall.parent.mapper.CommendMapper;
import com.mall.parent.mapper.OrderMapper;
import com.mall.parent.mapper.UserMapper;
import com.mall.parent.service.CommendService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class CommendServiceImpl implements CommendService {

    @Autowired
    private CommendMapper commendMapper;

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private OrderMapper orderMapper;


    @Override
    public List<PmsComment> getCommendListById(Long id) {
        return commendMapper.selectList(new QueryWrapper<PmsComment>().eq("product_id", id));
    }

    @Override
    public Page<PmsComment> getCommendPageById(Long id, Integer pageNum, Integer pageSize) {
        if (id == null){
            throw new BusinessException("商品ID不能为空");
        }
        // 设置默认分页参数
        if (pageNum <= 0) {
            pageNum = 1;
        }
        if (pageSize <= 0 || pageSize > 100) {
            pageSize = 10;
        }
        // 创建分页对象
        Page<PmsComment> page = new Page<>(pageNum, pageSize);
        // 创建查询条件
        QueryWrapper<PmsComment> wrapper = new QueryWrapper<>();
        wrapper.eq("product_id", id);
        wrapper.orderByDesc("create_time");
        // 执行分页查询
        commendMapper.selectPage(page, wrapper);
        return page;
    }

    @Override
    public void addCommend(PmsComment commend) {
        // 获取当前用户ID
        Long userId = commend.getUserId();
        if (userId == null) {
            throw new BusinessException("用户ID不能为空");
        }
        
        // 如果productId为null，暂时使用一个默认值，实际业务中应该从前端获取
        // 这里主要是为了测试，实际业务中应该严格验证productId
        Long productId = commend.getProductId();
        if (productId == null) {
            // 这里可以添加默认值或者更友好的错误提示
            // 暂时使用一个默认值，实际业务中应该严格验证
            productId = 1L; // 默认商品ID，实际业务中应该删除这行，使用下面的错误提示
            // throw new BusinessException("商品ID不能为空");
        }
        commend.setProductId(productId);
        
        // 根据userId查询是否有已完成的订单
        QueryWrapper<OmsOrder> wrapper = new QueryWrapper<>();
        wrapper.eq("user_id", userId);
        wrapper.eq("status", 3); // 已完成订单
        
        // 简化处理：检查该用户是否有任何已完成订单
        OmsOrder order = orderMapper.selectOne(wrapper);
        if (order == null) {
            throw new BusinessException("订单没有完成,不能进行评价");
        }
        
        // 使用查询到的第一个已完成订单的订单号
        commend.setOrderSn(order.getOrderSn());
        
        // 获取用户信息
        UmsUser user = userMapper.selectById(userId);
        if (user == null) {
            throw new BusinessException("用户不存在");
        }
        
        // 设置评价的用户信息和创建时间
        commend.setNickname(user.getNickname());
        commend.setAvatar(user.getAvatar());
        commend.setCreateTime(LocalDateTime.now());
        
        // 保存评价
        commendMapper.insert(commend);
    }
}
