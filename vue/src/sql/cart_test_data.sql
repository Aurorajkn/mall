-- 购物车测试数据SQL
-- 注意：请确保oms_cart_item表已创建，且字段与以下SQL匹配

-- 清空现有测试数据（可选）
-- DELETE FROM oms_cart_item WHERE user_id = 10;

-- 插入测试数据
INSERT INTO oms_cart_item (user_id, product_id, product_pic, product_name, product_price, quantity, create_date)
VALUES 
-- 电子产品类
(10, 1, 'https://picsum.photos/seed/earphone/80/80', '极简无线耳机 Noise Cancel', 1299.00, 1, NOW()),
(10, 2, 'https://picsum.photos/seed/watch/80/80', '智能运动手表 Pro', 899.00, 2, NOW()),
(10, 3, 'https://picsum.photos/seed/keyboard/80/80', '机械键盘 Cherry轴', 459.00, 1, NOW()),
(10, 4, 'https://picsum.photos/seed/monitor/80/80', '4K 高清显示器', 2199.00, 1, NOW()),

-- 家居用品类
(10, 5, 'https://picsum.photos/seed/sofa/80/80', '现代简约沙发', 3999.00, 1, NOW()),
(10, 6, 'https://picsum.photos/seed/table/80/80', '实木咖啡桌', 1299.00, 1, NOW()),

-- 服装类
(10, 7, 'https://picsum.photos/seed/jacket/80/80', '休闲夹克', 599.00, 2, NOW()),
(10, 8, 'https://picsum.photos/seed/shoes/80/80', '运动鞋', 399.00, 1, NOW());

-- 查询测试数据
SELECT * FROM oms_cart_item WHERE user_id = 10;
