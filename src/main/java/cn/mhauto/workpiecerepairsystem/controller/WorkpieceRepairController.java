package cn.mhauto.workpiecerepairsystem.controller;

import cn.mhauto.workpiecerepairsystem.common.result.ApiResult;
import cn.mhauto.workpiecerepairsystem.dto.req.RevokeRepairReq;
import cn.mhauto.workpiecerepairsystem.dto.req.WorkpieceRepairReq;
import cn.mhauto.workpiecerepairsystem.dto.resp.HistoryRecordResp;
import cn.mhauto.workpiecerepairsystem.dto.resp.ImageInfoResp;
import cn.mhauto.workpiecerepairsystem.service.WorkpieceRepairService;
import io.swagger.v3.oas.annotations.Operation;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.io.File;
import java.io.IOException;
import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/workpiece")
@CrossOrigin(originPatterns = "*", methods = {RequestMethod.GET, RequestMethod.POST}, allowCredentials = "true")
@Slf4j
public class WorkpieceRepairController {

    private final WorkpieceRepairService workpieceRepairService;

    @Operation(summary = "获取工件图片列表")
    @GetMapping("/pictures")
    public ApiResult<List<ImageInfoResp>> pictureNumbers() throws Exception {
        List<ImageInfoResp> imageInfoList = workpieceRepairService.getImageInfoList();
        return ApiResult.ok(imageInfoList, "获取图片列表成功");
    }

    @Operation(summary = "处理工件图片")
    @PostMapping("/repair")
    public ApiResult<String> pieceRepair(@RequestBody WorkpieceRepairReq req) {
        return workpieceRepairService.pieceRepair(req);
    }

    @Operation(summary = "获取图片文件")
    @GetMapping("/image")
    public ResponseEntity<Resource> getImage(@RequestParam String imagePath) throws IOException {
        File file = new File(imagePath);

        if (!file.exists()) {
            log.warn("图片文件不存在: {}", imagePath);
            return ResponseEntity.notFound().build();
        }

        Resource resource = new FileSystemResource(file);

        // 根据文件扩展名设置Content-Type
        String fileName = file.getName().toLowerCase();
        String contentType;
        if (fileName.endsWith(".jpg") || fileName.endsWith(".jpeg")) {
            contentType = "image/jpeg";
        } else if (fileName.endsWith(".png")) {
            contentType = "image/png";
        } else if (fileName.endsWith(".gif")) {
            contentType = "image/gif";
        } else if (fileName.endsWith(".bmp")) {
            contentType = "image/bmp";
        } else {
            contentType = "application/octet-stream";
        }
        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(contentType))
                .body(resource);
    }

    @Operation(summary = "获取24小时内的历史记录")
    @GetMapping("/history")
    public ApiResult<List<HistoryRecordResp>> getHistoryRecords() {
        List<HistoryRecordResp> historyRecords = workpieceRepairService.getHistoryRecords();
        return ApiResult.ok(historyRecords, "获取历史记录成功");
    }

    @Operation(summary = "撤销维修操作")
    @PostMapping("/revoke")
    public ApiResult<String> revokeRepair(@RequestBody RevokeRepairReq req) {
        String result = workpieceRepairService.revokeRepair(req);
        if ("撤销成功".equals(result)) {
            return ApiResult.ok(result);
        } else {
            return ApiResult.ok(result);
        }
    }
}
