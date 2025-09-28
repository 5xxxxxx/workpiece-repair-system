package cn.mhauto.workpiecerepairsystem.service;

import cn.mhauto.workpiecerepairsystem.common.result.ApiResult;
import cn.mhauto.workpiecerepairsystem.dto.req.RevokeRepairReq;
import cn.mhauto.workpiecerepairsystem.dto.req.WorkpieceRepairReq;
import cn.mhauto.workpiecerepairsystem.dto.resp.HistoryRecordResp;
import cn.mhauto.workpiecerepairsystem.dto.resp.ImageInfoResp;
import cn.mhauto.workpiecerepairsystem.entity.IgnoreRecordEntity;
import cn.mhauto.workpiecerepairsystem.entity.RepairSuccessRecordEntity;
import cn.mhauto.workpiecerepairsystem.entity.WorkpieceRepairRecordEntity;
import cn.mhauto.workpiecerepairsystem.mapper.IgnoreRecordMapper;
import cn.mhauto.workpiecerepairsystem.mapper.RepairSuccessRecordMapper;
import cn.mhauto.workpiecerepairsystem.mapper.WorkpieceRepairRecordMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.File;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;


@Service
@RequiredArgsConstructor
@Transactional(rollbackFor = Exception.class)
@Slf4j
public class WorkpieceRepairService {


    private final RepairSuccessRecordMapper repairSuccessRecordMapper;

    private final IgnoreRecordMapper ignoreRecordMapper;

    private final WorkpieceRepairRecordMapper workpieceRepairRecordMapper;

    /**
     * PLC IP地址配置
     */
    @Value("${plc.host:10.103.192.148}")
    private String plcHost;

    /**
     * PLC机架号配置
     */
    @Value("${plc.rack:0}")
    private int plcRack;

    /**
     * PLC插槽号配置
     */
    @Value("${plc.slot:1}")
    private int plcSlot;

    /**
     * 工件图片目录
     */
    @Value("${workpiece.piece-parts-path}")
    private String workPiecePartsPath;

    /**
     * 维修成功图片目录
     */
    @Value("${workpiece.repair-success-path}")
    private String repairSuccessPath;

    /**
     * 维修失败或忽略图片目录
     */
    @Value("${workpiece.repair-failed-path}")
    private String repairFailedPath;

    /**
     * 支持的图片格式
     */
    @Value("${workpiece.image-extensions}")
    private String imageExtensions;

    @Value("${app.server-url:http://localhost:8080}")
    private String serverUrl;


    /**
     * 从PLC获取车身编号
     * @return 车身编号，如果获取失败返回null
     */
    public String getCarNumberFromPlc() {
      /*  S7Config config = null;
        S7Client s7Client = null;


            // PLC数据配置
            config = new S7Config();
            config.setHost(plcHost);
            config.setRack(plcRack);
            config.setSlot(plcSlot);

            s7Client = new S7Client();
            s7Client.setConfig(config);

        try {
            // 尝试连接PLC
            if (s7Client.connect()) {
                // 读取工地用标志位，判断PLC是否有数据准备好
                boolean dataReady = s7Client.readBit(AreaType.DB, 3, 0, 1);

                if (dataReady) {
                    // 从PLC读取车身号数据（DB3.24开始的18个字节）
                    byte[] carNoBytes = s7Client.readBytes(AreaType.DB, 3, 24, 18);
                    String carNo = new String(carNoBytes).trim();

                    // 验证车身号是否有效（非空且长度合理）
                    if (carNo != null && !carNo.isEmpty() && carNo.length() <= 20) {
                        System.out.println("从PLC成功获取车身号: " + carNo);
                        return carNo;
                    } else {
                        System.out.println("PLC返回的车身号无效: " + carNo);
                        return null;
                    }
                } else {
                    System.out.println("PLC数据未准备好，标志位为false");
                    return null;
                }
            } else {
                System.out.println("无法连接到PLC，请检查网络和PLC状态");
                return null;
            }

        } catch (Exception e) {
            System.err.println("从PLC获取车身号时发生异常: " + e.getMessage());
            return null;
        } finally {
            // 确保断开PLC连接
            if (s7Client != null) {
                try {
                    s7Client.disconnect();
                } catch (Exception e) {
                    System.err.println("断开PLC连接时发生异常: " + e.getMessage());
                }
            }
        }
        return null;*/
        return "工件";
    }


    /**
     * 获取工件图片信息列表
     * 返回包含图片ID、名称和访问地址的对象数组
     * @return 图片信息列表
     */
    public List<ImageInfoResp> getImageInfoList() throws Exception {
        String carNumber = getCarNumberFromPlc();
        String imageNumber = generateImageNumber(carNumber);
        List<String> imagePaths = findBadPartsImagesByCarNumber(imageNumber);

        List<ImageInfoResp> imageInfoList = new ArrayList<>();

        for (int i = 0; i < imagePaths.size(); i++) {
            try {
                String imagePath = imagePaths.get(i);
                File file = new File(imagePath);
                String fileName = file.getName();

                // URL编码文件路径，处理中文和特殊字符
                String encodedPath = URLEncoder.encode(imagePath, StandardCharsets.UTF_8);

                // 构建HTTP访问链接
                String imageUrl = "/workpiece-repair/workpiece/image?imagePath=" + encodedPath;

                // 创建图片信息对象
                ImageInfoResp imageInfo = new ImageInfoResp();
                imageInfo.setId(i); // 数组索引作为ID
                imageInfo.setImageName(fileName);
                imageInfo.setImageUrl(imageUrl);
                imageInfoList.add(imageInfo);

            } catch (Exception e) {
                log.error("处理图片路径失败: {}", imagePaths.get(i), e);
            }
        }
        return imageInfoList;
    }


    /**
     * 使用车身编号根据某种规则拼接工件图片编号
     * @param carNumber 车身编号
     * @return 工件图片编号
     */
    public String generateImageNumber(String carNumber) {
        if (carNumber == null || carNumber.isEmpty()) {
            return null;
        }
        // todo 拼接图片编号
        String imageNumber = carNumber;
        return imageNumber;
    }



    /**
     * 根据工件编号从待处理工件文件夹中查找需要维修工件的图片
     * @param imageNumber 车身编号
     * @return 工件图片路径列表
     */
    public List<String> findBadPartsImagesByCarNumber(String imageNumber) throws Exception {

        List<String> imagePaths = new ArrayList<>();

        if (imageNumber == null || imageNumber.isEmpty()) {
            log.error("图片编号{}为空，无法查找图片",imageNumber);
            return imagePaths;
        }
        try {
            String[] extensions = imageExtensions.split(",");
            // 从工件目录中查找图片
            imagePaths = findImagesInDirectory(imageNumber, workPiecePartsPath, extensions);
        } catch (Exception e) {
            throw new Exception("查找图片失败");
        }
        return imagePaths;
    }

    /**
     * 在指定目录中查找包含车身编号的图片文件
     *
     * @param imageNumber 图片编号
     * @param workPiecePartsPath 子目录路径（OK或NG）
     * @param extensions 支持的图片格式数组
     * @return 匹配的图片路径列表
     */
    private List<String> findImagesInDirectory(String imageNumber, String workPiecePartsPath, String[] extensions) {

        List<String> imagePaths = new ArrayList<>();

        try {
            File directory = new File(workPiecePartsPath);

            if (!directory.exists() || !directory.isDirectory()) {
                log.error("目录不存在或不是有效目录{}: ",workPiecePartsPath);
                return imagePaths;
            }

            // 遍历目录中的所有文件
            File[] files = directory.listFiles();
            if (files != null) {
                for (File file : files) {
                    if (file.isFile()) {
                        String fileName = file.getName().toLowerCase();
                        //String fileName = file.getName();
                        // 匹配文件名
                        if (fileName.contains(imageNumber.toLowerCase())) {
                            // 检查文件扩展名是否支持
                            for (String ext : extensions) {
                                if (fileName.endsWith("." + ext.trim().toLowerCase())) {
                                    imagePaths.add(file.getAbsolutePath());
                                    break;
                                }
                            }
                        }
                    }
                }
            }

        } catch (Exception e) {
           log.error("获取目录{}文件失败",workPiecePartsPath);
        }
        return imagePaths;
    }

    /**
     * 工件图片处理逻辑
     * @param req
     */
    public ApiResult<String> pieceRepair(WorkpieceRepairReq req) {
        if (req.getRepairStatus().equals("0")) {
            //processRepairFailedOrIgnore(req.getImageName());
            processWorkpieceRepair(req.getImageName(), req.getRepairStatus());
            return ApiResult.ok("工件已忽略");
        }else {
            //processRepairSuccess(req.getImageName());
            processWorkpieceRepair(req.getImageName(), req.getRepairStatus());
            return ApiResult.ok("工件维修成功");
        }
    }

    /**
     * 统一的工件维修处理逻辑
     * @param imageNumber 图片编号
     * @param repairStatus 维修状态：1-维修成功，0-忽略/维修失败
     */
   /* @Transactional(rollbackFor = Exception.class)
    public void processWorkpieceRepair(String imageNumber, String repairStatus) {
        try {
            // 1. 查找坏工件目录中的图片
            List<String> badPartsImages = findBadPartsImagesByCarNumber(imageNumber);

            if (badPartsImages.isEmpty()) {
                log.warn("未找到图片{}对应的文件", imageNumber);
                return;
            }

            // 2. 根据维修状态决定目标目录
            String targetDirectory;
            Integer statusValue;
            String statusDescription;

            if ("1".equals(repairStatus)) {
                targetDirectory = repairSuccessPath;
                statusValue = 1;
                statusDescription = "维修成功";
            } else {
                targetDirectory = repairFailedPath;
                statusValue = 0;
                statusDescription = "忽略/维修失败";
            }

            // 3. 移动图片到对应目录
            List<String> movedImages = new ArrayList<>();
            for (String imagePath : badPartsImages) {
                String newPath = moveImageToDirectory(imagePath, targetDirectory);
                if (newPath != null) {
                    movedImages.add(newPath);
                }
            }

            if (movedImages.isEmpty()) {
                log.error("移动图片{}失败", imageNumber);
                throw new RuntimeException("图片移动失败");
            }

            // 4. 记录到统一的维修记录表
            WorkpieceRepairRecordEntity record = new WorkpieceRepairRecordEntity();
            record.setRecordTime(LocalDateTime.now());
            record.setImageNumber(imageNumber);
            record.setRepairStatus(statusValue);

            workpieceRepairRecordMapper.insert(record);

            log.info("工件{}处理完成，状态：{}", imageNumber, statusDescription);

        } catch (Exception e) {
            log.error("处理工件{}异常", imageNumber, e);
            //throw e; // 重新抛出异常，触发事务回滚
        }
    }*/

    /**
     * 统一的工件维修处理逻辑
     * @param imageNumber 图片编号
     * @param repairStatus 维修状态：1-维修成功，0-忽略/维修失败
     */
    @Transactional(rollbackFor = Exception.class)
    public void processWorkpieceRepair(String imageNumber, String repairStatus) {
        try {
            // 1. 查找坏工件目录中的图片
            List<String> badPartsImages = findBadPartsImagesByCarNumber(imageNumber);

            if (badPartsImages.isEmpty()) {
                log.warn("未找到图片{}对应的文件", imageNumber);
                return;
            }

            // 2. 根据维修状态决定目标目录
            String targetDirectory;
            Integer statusValue;
            String statusDescription;

            if ("1".equals(repairStatus)) {
                targetDirectory = repairSuccessPath;
                statusValue = 1;
                statusDescription = "维修成功";
            } else {
                targetDirectory = repairFailedPath;
                statusValue = 0;
                statusDescription = "忽略/维修失败";
            }

            // 3. 移动图片到对应目录
            List<String> movedImages = new ArrayList<>();
            String finalImagePath = null; // 记录最终移动后的路径

            for (String imagePath : badPartsImages) {
                String newPath = moveImageToDirectory(imagePath, targetDirectory);
                if (newPath != null) {
                    movedImages.add(newPath);
                    finalImagePath = newPath; // 记录最后一个成功移动的路径
                }
            }

            if (movedImages.isEmpty()) {
                log.error("移动图片{}失败", imageNumber);
                throw new RuntimeException("图片移动失败");
            }

            // 4. 检查是否已存在记录，避免重复插入
            WorkpieceRepairRecordEntity existingRecord = workpieceRepairRecordMapper.selectByImageNumber(imageNumber);
            if (existingRecord != null) {
                log.warn("图片{}已存在维修记录，更新状态", imageNumber);
                existingRecord.setRepairStatus(statusValue);
                existingRecord.setRecordTime(LocalDateTime.now());
                existingRecord.setImagePath(finalImagePath); // 更新图片路径
                workpieceRepairRecordMapper.updateById(existingRecord);
            } else {
                // 5. 记录到统一的维修记录表
                WorkpieceRepairRecordEntity record = new WorkpieceRepairRecordEntity();
                record.setRecordTime(LocalDateTime.now());
                record.setImageNumber(imageNumber);
                record.setRepairStatus(statusValue);
                record.setImagePath(finalImagePath); // 设置图片路径

                workpieceRepairRecordMapper.insert(record);
            }

            log.info("工件{}处理完成，状态：{}，图片路径：{}", imageNumber, statusDescription, finalImagePath);

        } catch (Exception e) {
            log.error("处理工件{}异常", imageNumber, e);
        }
    }

    /**
     * 将图片文件移动到指定目录
     *
     * @param sourcePath 源文件路径
     * @param targetDirectoryName 目标目录名称
     * @return 移动后的新文件路径，失败返回null*/


    private String moveImageToDirectory(String sourcePath, String targetDirectoryName) {
        try {
            File sourceFile = new File(sourcePath);
            if (!sourceFile.exists() || !sourceFile.isFile()) {
                log.error("源文件{}不存在",sourcePath);
                return null;
            }

            // 构建目标目录路径
            File targetDir = new File(targetDirectoryName);

            // 确保目标目录存在
            if (!targetDir.exists() && !targetDir.mkdirs()) {
                log.error("创建目标目录失败: {}", targetDirectoryName);
                return null;
            }

            // 构建目标文件路径
            String fileName = sourceFile.getName();
            File targetFile = new File(targetDir, fileName);

            // 如果目标文件已存在，添加时间戳避免冲突
            if (targetFile.exists()) {
                String nameWithoutExt = fileName.substring(0, fileName.lastIndexOf('.'));
                String extension = fileName.substring(fileName.lastIndexOf('.'));
                String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("_HHmmss"));
                fileName = nameWithoutExt + timestamp + extension;
                targetFile = new File(targetDir, fileName);
            }

            // 移动文件
            if (sourceFile.renameTo(targetFile)) {
                log.info("图片移动成功,从{}移动到{}",sourcePath,targetFile.getAbsolutePath());
                return targetFile.getAbsolutePath();
            } else {
                log.error("图片移动失败,从{}移动到{}",sourcePath,targetFile.getAbsolutePath());
                return null;
            }
        } catch (Exception e) {
            log.error("移动图片时发生异常");
            return null;
        }
    }

    public List<HistoryRecordResp> getHistoryRecords() {
        // 计算24小时前的时间
        LocalDateTime twentyFourHoursAgo = LocalDateTime.now().minusHours(24);

        // 查询24小时内的记录
        List<WorkpieceRepairRecordEntity> records = workpieceRepairRecordMapper.selectByTimeRange(
                twentyFourHoursAgo, LocalDateTime.now());

        // 转换为响应DTO
        List<HistoryRecordResp> historyRecords = new ArrayList<>();
        for (WorkpieceRepairRecordEntity record : records) {
            HistoryRecordResp resp = new HistoryRecordResp();
            resp.setId(record.getId());
            resp.setImageName(record.getImageNumber());
            resp.setRepairStatus(record.getRepairStatus());
            resp.setRecordTime(record.getRecordTime().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));

            // 构建图片URL
            if (record.getImagePath() != null) {
                try {
                    String encodedPath = URLEncoder.encode(record.getImagePath(), StandardCharsets.UTF_8.toString());
                    resp.setImageUrl("/workpiece-repair/workpiece/image?imagePath=" + encodedPath);
                } catch (Exception e) {
                    log.error("编码图片路径失败: {}", record.getImagePath(), e);
                    resp.setImageUrl("");
                }
            } else {
                resp.setImageUrl("");
            }

            historyRecords.add(resp);
        }

        return historyRecords;
    }

    @Transactional(rollbackFor = Exception.class)
    public String revokeRepair(RevokeRepairReq req) {
        try {
            String imageName = req.getImageName();
            Integer currentStatus = req.getCurrentStatus();

            // 1. 根据图片名查找记录
            WorkpieceRepairRecordEntity record = workpieceRepairRecordMapper.selectByImageNumber(imageName);
            if (record == null) {
                return "未找到对应的维修记录";
            }

            // 2. 验证状态是否匹配
            if (!currentStatus.equals(record.getRepairStatus())) {
                return "当前状态与记录不匹配，无法撤销";
            }

            // 3. 根据当前状态确定源目录和目标目录
            String sourceDirectory; // 当前图片所在目录
            String targetDirectory = workPiecePartsPath; // 目标目录（原始坏件目录）

            if (currentStatus == 1) {
                // 维修成功 -> 移动到原始目录
                sourceDirectory = repairSuccessPath;
            } else {
                // 忽略/维修失败 -> 移动到原始目录
                sourceDirectory = repairFailedPath;
            }

            // 4. 查找源目录中的图片文件
            List<String> sourceImages = findImagesInDirectory(sourceDirectory, imageName);
            if (sourceImages.isEmpty()) {
                return "在源目录中未找到对应的图片文件";
            }

            // 5. 移动图片回原始目录
            List<String> movedImages = new ArrayList<>();

            for (String sourceImagePath : sourceImages) {
                String newPath = moveImageToDirectory(sourceImagePath, targetDirectory);
                if (newPath != null) {
                    movedImages.add(newPath);
                }
            }

            if (movedImages.isEmpty()) {
                return "图片移动失败";
            }

            // 6. 删除数据库记录
            int deleteResult = workpieceRepairRecordMapper.deleteById(record.getId());
            if (deleteResult <= 0) {
                return "删除记录失败";
            }

            log.info("工件{}撤销成功，已移动回原始目录并删除记录", imageName);
            return "撤销成功";

        } catch (Exception e) {
            log.error("撤销工件{}异常", req.getImageName(), e);
            throw new RuntimeException("撤销失败：" + e.getMessage());
        }
    }

    /**
     * 在指定目录中查找包含指定名称的图片文件
     * @param directoryPath 目录路径
     * @param imageName 图片名称
     * @return 图片文件路径列表
     */
    private List<String> findImagesInDirectory(String directoryPath, String imageName) {
        List<String> imagePaths = new ArrayList<>();
        File directory = new File(directoryPath);

        if (!directory.exists() || !directory.isDirectory()) {
            log.warn("目录不存在: {}", directoryPath);
            return imagePaths;
        }

        String[] extensions = imageExtensions.split(",");
        File[] files = directory.listFiles();

        if (files != null) {
            for (File file : files) {
                if (file.isFile()) {
                    String fileName = file.getName().toLowerCase();
                    // 检查文件名是否包含图片名称
                    if (fileName.contains(imageName.toLowerCase())) {
                        // 检查文件扩展名
                        for (String ext : extensions) {
                            if (fileName.endsWith("." + ext.trim())) {
                                imagePaths.add(file.getAbsolutePath());
                                break;
                            }
                        }
                    }
                }
            }
        }

        return imagePaths;
    }

}
