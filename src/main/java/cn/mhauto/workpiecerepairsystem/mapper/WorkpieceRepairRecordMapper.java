package cn.mhauto.workpiecerepairsystem.mapper;

import cn.mhauto.workpiecerepairsystem.entity.WorkpieceRepairRecordEntity;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.time.LocalDateTime;
import java.util.List;

public interface WorkpieceRepairRecordMapper extends BaseMapper<WorkpieceRepairRecordEntity> {

    /**
     * 根据图片编号查询记录
     * @param imageNumber 图片编号
     * @return 维修记录
     */
    @Select("SELECT * FROM workpiece_repair_record WHERE image_number = #{imageNumber}")
    WorkpieceRepairRecordEntity selectByImageNumber(@Param("imageNumber") String imageNumber);


    /**
     * 根据时间范围查询记录
     * @param startTime 开始时间
     * @param endTime 结束时间
     * @return 维修记录列表
     */
    @Select("SELECT * FROM workpiece_repair_record WHERE record_time BETWEEN #{startTime} AND #{endTime} ORDER BY record_time DESC")
    List<WorkpieceRepairRecordEntity> selectByTimeRange(@Param("startTime") LocalDateTime startTime,
                                                        @Param("endTime") LocalDateTime endTime);


}
