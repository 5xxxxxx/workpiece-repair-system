
CREATE TABLE `workpiece_repair_record`  (
                                            `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID',
                                            `record_time` datetime NOT NULL COMMENT '记录时间',
                                            `image_number` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '图片编号',
                                            `repair_status` tinyint NOT NULL DEFAULT 1 COMMENT '维修状态：1-维修成功，0-忽略/维修失败',
                                            `image_path` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '图片文件地址',
                                            PRIMARY KEY (`id`) USING BTREE,
                                            INDEX `idx_record_time`(`record_time` ASC) USING BTREE,
                                            INDEX `idx_image_number`(`image_number` ASC) USING BTREE,
                                            INDEX `idx_repair_status`(`repair_status` ASC) USING BTREE,
                                            INDEX `idx_image_path`(`image_path` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 27 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '工件维修记录表' ROW_FORMAT = Dynamic;