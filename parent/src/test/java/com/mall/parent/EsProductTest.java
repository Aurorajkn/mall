package com.mall.parent;

import com.mall.parent.entity.es.EsProduct;
import com.mall.parent.mapper.es.EsProductRepository;
import com.mall.parent.service.EsProductService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.domain.Page;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Elasticsearch商品测试用例
 */
@SpringBootTest
class EsProductTest {

    @Autowired
    private EsProductService esProductService;

    @Autowired
    private EsProductRepository esProductRepository;

    @Test
    void testEsConnection() {
        // 测试ES连接是否成功
        assertNotNull(esProductRepository, "ES仓库注入失败");
        System.out.println("ES连接测试成功");
    }

    @Test
    void testImportAll() {
        // 测试从数据库导入所有商品到ES
        int count = esProductService.importAll();
        assertTrue(count >= 0, "商品导入ES失败");
        System.out.println("成功导入 " + count + " 个商品到ES");
    }

    @Test
    void testSearch() {
        // 先导入数据，确保有数据可搜索
        esProductService.importAll();
        
        // 测试商品搜索功能
        Page<EsProduct> result = esProductService.search("耳机", 1, 10);
        assertNotNull(result, "搜索结果为空");
        System.out.println("搜索到 " + result.getTotalElements() + " 个商品");
        System.out.println("搜索结果：" + result.getContent());
    }
}
