package cn.mhauto.workpiecerepairsystem.service.impl;

import cn.mhauto.workpiecerepairsystem.entity.IgnoreRecordEntity;
import cn.mhauto.workpiecerepairsystem.mapper.IgnoreRecordMapper;
import cn.mhauto.workpiecerepairsystem.service.IgnoreRecordService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;

@Service
public class IgnoreRecordServiceImpl extends ServiceImpl<IgnoreRecordMapper, IgnoreRecordEntity>
        implements IgnoreRecordService {
}
