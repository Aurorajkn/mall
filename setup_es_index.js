const { Client } = require('@elastic/elasticsearch');

async function setupIndex() {
  const client = new Client({
    node: 'http://localhost:9200'
  });

  try {
    // 检查索引是否存在
    const indexExists = await client.indices.exists({ index: 'product' });
    if (indexExists.body) {
      console.log('索引 product 已存在，将删除后重新创建');
      await client.indices.delete({ index: 'product' });
    }

    // 创建索引，包含同义词过滤器和拼音分析器
    await client.indices.create({
      index: 'product',
      body: {
        settings: {
          number_of_shards: 1,
          number_of_replicas: 0,
          analysis: {
            filter: {
              // 同义词过滤器
              synonym_filter: {
                type: 'synonym',
                synonyms_path: 'synonyms.txt' // 同义词文件路径
              },
              // 拼音过滤器
              pinyin_filter: {
                type: 'pinyin',
                first_letter: 'prefix',
                padding_char: ' ',
                keep_full_pinyin: true,
                keep_joined_full_pinyin: true,
                keep_original: true
              }
            },
            analyzer: {
              // 中文分词+同义词分析器
              ik_synonym_analyzer: {
                tokenizer: 'ik_max_word',
                filter: ['synonym_filter']
              },
              // 拼音分析器
              pinyin_analyzer: {
                tokenizer: 'ik_max_word',
                filter: ['pinyin_filter']
              },
              // 混合分析器（中文分词+同义词+拼音）
              mixed_analyzer: {
                tokenizer: 'ik_max_word',
                filter: ['synonym_filter', 'pinyin_filter']
              }
            }
          }
        },
        mappings: {
          properties: {
            id: {
              type: 'long'
            },
            categoryId: {
              type: 'long'
            },
            name: {
              type: 'text',
              analyzer: 'mixed_analyzer',
              search_analyzer: 'ik_synonym_analyzer',
              fields: {
                keyword: {
                  type: 'keyword',
                  ignore_above: 256
                },
                pinyin: {
                  type: 'text',
                  analyzer: 'pinyin_analyzer'
                }
              }
            },
            subTitle: {
              type: 'text',
              analyzer: 'mixed_analyzer',
              search_analyzer: 'ik_synonym_analyzer',
              fields: {
                keyword: {
                  type: 'keyword',
                  ignore_above: 256
                },
                pinyin: {
                  type: 'text',
                  analyzer: 'pinyin_analyzer'
                }
              }
            },
            brand: {
              type: 'text',
              analyzer: 'mixed_analyzer',
              search_analyzer: 'ik_synonym_analyzer',
              fields: {
                keyword: {
                  type: 'keyword',
                  ignore_above: 256
                },
                pinyin: {
                  type: 'text',
                  analyzer: 'pinyin_analyzer'
                }
              }
            },
            price: {
              type: 'double'
            },
            originalPrice: {
              type: 'double'
            },
            stock: {
              type: 'integer'
            },
            sale: {
              type: 'integer'
            },
            description: {
              type: 'text',
              analyzer: 'ik_max_word',
              search_analyzer: 'ik_synonym_analyzer'
            },
            publishStatus: {
              type: 'integer'
            },
            createTime: {
              type: 'text'
            }
          }
        }
      }
    });

    console.log('索引 product 创建成功，包含同义词过滤器和拼音分析器');

  } catch (error) {
    console.error('设置ES索引失败:', error);
  } finally {
    client.close();
  }
}

setupIndex();