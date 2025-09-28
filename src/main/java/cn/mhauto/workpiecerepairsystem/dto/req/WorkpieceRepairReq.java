package cn.mhauto.workpiecerepairsystem.dto.req;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class WorkpieceRepairReq {

    /**
     * 工件图片名称
     */
    @Schema(description = "工件图片名称")
    private String imageName;

    /**
     * 维修处理状态 - 0:忽略 1:维修成功
     */
    @Schema(description = "维修处理状态 - 0:忽略 1:维修成功")
    private String repairStatus;

}
