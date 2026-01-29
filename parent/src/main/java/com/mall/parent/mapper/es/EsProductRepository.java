package com.mall.parent.mapper.es;

import com.mall.parent.entity.es.EsProduct;
import org.springframework.data.elasticsearch.repository.ElasticsearchRepository;
import org.springframework.stereotype.Repository;

/**
 * 商品ES操作Repository
 */
@Repository
public interface EsProductRepository extends ElasticsearchRepository<EsProduct, Long> {
}
