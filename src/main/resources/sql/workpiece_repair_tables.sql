CREATE TABLE workpiece_repair_record (
                                         id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '主键ID',
                                         record_time DATETIME NOT NULL COMMENT '记录时间',
                                         image_number VARCHAR(64) NOT NULL COMMENT '图片编号',
                                         repair_status TINYINT NOT NULL DEFAULT 1 COMMENT '维修状态：1-维修成功，0-忽略/维修失败',
                                         INDEX idx_record_time (record_time),
                                         INDEX idx_image_number (image_number),
                                         INDEX idx_repair_status (repair_status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='工件维修记录表';
