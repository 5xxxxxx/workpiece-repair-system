package cn.mhauto.workpiecerepairsystem.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@AllArgsConstructor
@NoArgsConstructor
@TableName("ignore_record")
public class IgnoreRecordEntity {
    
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
}
