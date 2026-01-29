const { Client } = require('@elastic/elasticsearch');

async function checkMapping() {
  const client = new Client({
    node: 'http://localhost:9200'
  });

  try {
    // 检查索引是否存在
    const indexExists = await client.indices.exists({ index: 'product' });
    if (!indexExists.body) {
      console.log('索引 product 不存在');
      return;
    }

    // 获取索引映射
    const mapping = await client.indices.getMapping({ index: 'product' });
    console.log('当前索引映射:', JSON.stringify(mapping.body.product, null, 2));

    // 获取索引设置
    const settings = await client.indices.getSettings({ index: 'product' });
    console.log('当前索引设置:', JSON.stringify(settings.body.product, null, 2));

  } catch (error) {
    console.error('检查ES映射失败:', error);
  } finally {
    client.close();
  }
}

checkMapping();