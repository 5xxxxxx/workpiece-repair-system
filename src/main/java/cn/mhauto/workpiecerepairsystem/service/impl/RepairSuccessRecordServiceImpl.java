package cn.mhauto.workpiecerepairsystem.service.impl;

import cn.mhauto.workpiecerepairsystem.entity.RepairSuccessRecordEntity;
import cn.mhauto.workpiecerepairsystem.mapper.RepairSuccessRecordMapper;
import cn.mhauto.workpiecerepairsystem.service.RepairSuccessRecordService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;

@Service
public class RepairSuccessRecordServiceImpl extends ServiceImpl<RepairSuccessRecordMapper, RepairSuccessRecordEntity>
        implements RepairSuccessRecordService {
}
