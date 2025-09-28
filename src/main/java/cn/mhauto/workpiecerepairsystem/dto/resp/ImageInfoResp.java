package cn.mhauto.workpiecerepairsystem.dto.resp;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ImageInfoResp {
    
    /**
     * 图片ID - 在数组中的索引位置
     */
    private Integer id;
    
    /**
     * 图片名称
     */
    private String imageName;
    
    /**
     * 图片访问地址
     */
    private String imageUrl;
}