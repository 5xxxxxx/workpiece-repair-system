package cn.mhauto.workpiecerepairsystem.dto.req;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Schema(description = "撤销请求")
public class RevokeRepairReq {
    
    @Schema(description = "工件图片名称")
    private String imageName;
    
    @Schema(description = "当前状态：0-忽略/维修失败，1-维修成功")
    private Integer currentStatus;
}