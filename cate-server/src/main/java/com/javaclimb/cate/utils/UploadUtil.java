package com.javaclimb.cate.utils;

import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.UUID;

/**
 * 上传落盘统一入口：扩展名白名单 + 大小限制 + UUID 重命名，避免原始文件名带来的路径穿越和执行风险。
 */
public final class UploadUtil {

    private static final List<String> ALLOWED_EXT =
            Arrays.asList("jpg", "jpeg", "png", "gif", "webp", "bmp");

    private static final long MAX_SIZE = 5L * 1024 * 1024;

    private UploadUtil() {
    }

    /**
     * 保存图片，返回可直接入库的相对地址，如 /avatorImages/xxx.jpg
     *
     * @param file   上传文件
     * @param subDir 项目根目录下的子目录名
     */
    public static String saveImage(MultipartFile file, String subDir) throws IOException {
        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException("文件为空");
        }
        if (file.getSize() > MAX_SIZE) {
            throw new IllegalArgumentException("图片不能超过 5MB");
        }
        String ext = extensionOf(file.getOriginalFilename());
        if (!ALLOWED_EXT.contains(ext)) {
            throw new IllegalArgumentException("只允许上传 jpg/jpeg/png/gif/webp/bmp 图片");
        }
        File dir = new File(System.getProperty("user.dir") + File.separator + subDir);
        if (!dir.exists() && !dir.mkdirs()) {
            throw new IOException("无法创建上传目录");
        }
        String fileName = UUID.randomUUID().toString().replace("-", "") + "." + ext;
        File dest = new File(dir, fileName);
        if (!dest.getCanonicalPath().startsWith(dir.getCanonicalPath() + File.separator)) {
            throw new IllegalArgumentException("非法的文件路径");
        }
        file.transferTo(dest);
        return "/" + subDir + "/" + fileName;
    }

    private static String extensionOf(String name) {
        if (name == null) {
            return "";
        }
        int dot = name.lastIndexOf('.');
        if (dot < 0 || dot == name.length() - 1) {
            return "";
        }
        return name.substring(dot + 1).toLowerCase(Locale.ROOT);
    }
}