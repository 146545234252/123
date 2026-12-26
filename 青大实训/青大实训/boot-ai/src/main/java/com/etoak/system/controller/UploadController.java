package com.etoak.system.controller;

import cn.hutool.core.io.file.FileNameUtil;
import cn.hutool.core.util.IdUtil;
import cn.hutool.core.util.StrUtil;
import com.etoak.properties.ImageProperties;
import com.etoak.system.vo.ResultVO;
import org.apache.commons.lang3.ObjectUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;

@RestController
@RequestMapping("/upload")
public class UploadController {

    @Autowired
    ImageProperties imageProperties;

    /**
     * post /upload/img
     * 1、文件不能为空(不能null，文件大小不能是0)
     * 2、验证文件类型
     * 3、修改文件名称
     * 4、创建上传目录
     * 5、创建目标文件
     * 6、上传
     */
    @PostMapping("/file")
    public ResultVO<String> upload(MultipartFile file) throws IOException {
        if (ObjectUtils.isEmpty(file) || file.isEmpty()) {
            return ResultVO.failed("文件不能为空！");
        }

//        if (!imageProperties.getTypeList().contains(file.getContentType())) {
//            return ResultVO.failed("仅支持jpg、png格式");
//        }

        /* 修改文件名称 */
        String originalFilename = file.getOriginalFilename();
        String suffix = FileNameUtil.getSuffix(originalFilename);
        String uuid = IdUtil.simpleUUID();
        String filename = StringUtils.join(uuid, StrUtil.DOT, suffix);

        /* 创建上传目录 */
        File uploadDir = new File(imageProperties.getUploadDir());
        if (!uploadDir.exists()) {
            uploadDir.mkdirs();
        }

        // 创建目标文件
        File destFile = new File(uploadDir, filename);

        // 上传
        file.transferTo(destFile);

        // 访问地址 /pics/uuid.png
        String path = imageProperties.getPrefix().endsWith("/") ?
                imageProperties.getPrefix() + filename :
                imageProperties.getPrefix() + "/" + filename;
        return ResultVO.success(path);
    }
}
