package com.cafeproject.domain.product.service;

import com.cafeproject.domain.product.exception.ProductError;
import com.cafeproject.domain.product.repository.ProductRepository;
import com.cafeproject.domain.product.validation.ImageUrlProperties;
import com.cafeproject.global.globalExceptionHandler.BusinessException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.UUID;
import java.util.regex.Pattern;

/**
 * 상품 이미지 저장 (#188)
 *
 * 이미지 서버가 생기기 전까지 백엔드가 자기 폴더(app.image.upload-dir)에 저장하고,
 * /uploads/products/** 로 내려준다 (WebMvcConfig). DB에는 "/uploads/products/<이름>" 경로만 저장한다.
 * 나중에 이미지 서버(S3 등)로 바꿀 때는 이 클래스의 store()·delete()와 WebMvcConfig만 바꾸면 된다.
 */
@Slf4j
@Component
public class ProductImageStorage {

    public static final String URL_PREFIX = "/uploads/products/";
    public static final long MAX_BYTES = 5L * 1024 * 1024; // 5MB

    // store()가 만드는 이름 형식 (uuid.확장자). 이 형식이 아니면 지우지 않는다 (경로 조작 방지)
    private static final Pattern STORED_NAME = Pattern.compile("^[0-9a-f]{8}(-[0-9a-f]{4}){3}-[0-9a-f]{12}\\.(png|jpg|gif|webp)$");

    private final Path uploadDir;
    private final ProductRepository productRepository;

    public ProductImageStorage(ImageUrlProperties properties, ProductRepository productRepository) {
        this.uploadDir = Path.of(properties.uploadDir()).toAbsolutePath().normalize();
        this.productRepository = productRepository;
    }

    /**
     * 업로드한 이미지 삭제. 업로드는 됐는데 상품 저장이 실패했을 때 프론트가 정리용으로 부른다.
     * 상품이 쓰고 있는 이미지는 지우지 않는다 (IMAGE_IN_USE).
     */
    public void delete(String name) {
        if (name == null || !STORED_NAME.matcher(name).matches()) {
            throw new BusinessException(ProductError.IMAGE_NOT_FOUND);
        }
        if (productRepository.existsByImageUrl(URL_PREFIX + name)) {
            throw new BusinessException(ProductError.IMAGE_IN_USE);
        }
        try {
            if (!Files.deleteIfExists(uploadDir.resolve(name))) {
                throw new BusinessException(ProductError.IMAGE_NOT_FOUND);
            }
        } catch (IOException e) {
            throw new UncheckedIOException("상품 이미지를 지우지 못했습니다: " + name, e);
        }
    }

    /**
     * 더 이상 쓰지 않는 업로드 이미지 정리. 상품 수정으로 이미지가 바뀐 뒤(커밋 후) ProductService가 부른다.
     * - 우리가 업로드한 파일(/uploads/products/<uuid>.<확장자>)만 지운다. /images/... 나 외부 주소는 건드리지 않는다
     * - 다른 상품이 아직 쓰고 있으면 지우지 않는다
     * - 정리용이라 실패해도 예외를 던지지 않고 로그만 남긴다 (수정 자체는 이미 끝났으므로)
     */
    public void deleteIfUnused(String imageUrl) {
        if (imageUrl == null || !imageUrl.startsWith(URL_PREFIX)) {
            return;
        }
        String name = imageUrl.substring(URL_PREFIX.length());
        if (!STORED_NAME.matcher(name).matches() || productRepository.existsByImageUrl(imageUrl)) {
            return;
        }
        try {
            Files.deleteIfExists(uploadDir.resolve(name));
        } catch (IOException e) {
            log.warn("쓰지 않는 상품 이미지를 지우지 못했습니다: {}", imageUrl, e);
        }
    }

    public Path uploadDir() {
        return uploadDir;
    }

    /** 저장하고 imageUrl로 쓸 경로를 돌려준다. 예: /uploads/products/3f2a...-....png */
    public String store(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new BusinessException(ProductError.IMAGE_REQUIRED);
        }
        if (file.getSize() > MAX_BYTES) {
            throw new BusinessException(ProductError.IMAGE_TOO_LARGE);
        }

        // 확장자·Content-Type은 보낸 쪽이 마음대로 정할 수 있으므로 파일 앞부분으로 실제 형식을 확인한다
        // SVG는 스크립트를 담을 수 있어서 받지 않는다
        String extension = sniffExtension(file);
        String name = UUID.randomUUID() + "." + extension;

        try {
            Files.createDirectories(uploadDir);
            try (InputStream in = file.getInputStream()) {
                Files.copy(in, uploadDir.resolve(name));
            }
        } catch (IOException e) {
            throw new UncheckedIOException("상품 이미지를 저장하지 못했습니다: " + name, e);
        }
        return URL_PREFIX + name;
    }

    private String sniffExtension(MultipartFile file) {
        byte[] head;
        try (InputStream in = file.getInputStream()) {
            head = in.readNBytes(12);
        } catch (IOException e) {
            throw new UncheckedIOException("업로드한 파일을 읽지 못했습니다.", e);
        }

        if (startsWith(head, 0, 0x89, 0x50, 0x4e, 0x47, 0x0d, 0x0a, 0x1a, 0x0a)) return "png";
        if (startsWith(head, 0, 0xff, 0xd8, 0xff)) return "jpg";
        if (startsWith(head, 0, 0x47, 0x49, 0x46, 0x38)) return "gif";
        if (startsWith(head, 0, 0x52, 0x49, 0x46, 0x46) && startsWith(head, 8, 0x57, 0x45, 0x42, 0x50)) return "webp";
        throw new BusinessException(ProductError.IMAGE_TYPE_NOT_ALLOWED);
    }

    private static boolean startsWith(byte[] bytes, int offset, int... signature) {
        if (bytes.length < offset + signature.length) {
            return false;
        }
        return Arrays.equals(
                Arrays.copyOfRange(bytes, offset, offset + signature.length),
                toBytes(signature));
    }

    private static byte[] toBytes(int[] values) {
        byte[] bytes = new byte[values.length];
        for (int i = 0; i < values.length; i++) {
            bytes[i] = (byte) values[i];
        }
        return bytes;
    }
}
