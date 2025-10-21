package cn.mhauto.workpiecerepairsystem.dto.resp;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ImageInfoResp {

    @Schema(description = "图片ID")
    private Integer id;

    @Schema(description = "图片名称")
    private String imageName;

    @Schema(description = "图片访问地址")
    private String imageUrl;
}