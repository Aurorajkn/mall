package com.mall.parent.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.mall.parent.entity.PmsComment;

import java.util.List;

public interface CommendService {

    
    Page<PmsComment> getCommendPageById(Long id, Integer pageNum, Integer pageSize);

    void addCommend(PmsComment commend);

    List<PmsComment> getCommendListById(Long id);
}
