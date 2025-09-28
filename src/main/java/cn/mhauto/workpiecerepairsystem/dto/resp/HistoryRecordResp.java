package cn.mhauto.workpiecerepairsystem.dto.resp;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Schema(description = "历史记录响应")
public class HistoryRecordResp {
    
    @Schema(description = "记录ID")
    private Long id;
    
    @Schema(description = "工件图片名称")
    private String imageName;
    
    @Schema(description = "处理状态：0-忽略/维修失败，1-维修成功")
    private Integer repairStatus;
    
    @Schema(description = "记录时间")
    private String recordTime;
    
    @Schema(description = "图片URL地址")
    private String imageUrl;
}