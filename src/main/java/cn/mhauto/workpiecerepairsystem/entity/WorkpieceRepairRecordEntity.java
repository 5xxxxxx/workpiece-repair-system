package cn.mhauto.workpiecerepairsystem.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@AllArgsConstructor
@NoArgsConstructor
@TableName("workpiece_repair_record")
public class WorkpieceRepairRecordEntity {

    /**
     * 主键ID
     */
    private Long id;

    /**
     * 记录时间
     */
    private LocalDateTime recordTime;

    /**
     * 图片编号
     */
    private String imageNumber;

    /**
     * 维修状态：1-维修成功，0-忽略/维修失败
     */
    private Integer repairStatus;

    /**
     * 图片文件地址
     */
    private String imagePath;
}