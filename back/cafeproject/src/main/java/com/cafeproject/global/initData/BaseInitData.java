package com.cafeproject.global.initData;

import com.cafeproject.domain.product.entity.Product;
import com.cafeproject.domain.product.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * 서버 시작 시 기본 상품 4종을 넣는다 (#32)
 * - 테스트(test 프로필)에서는 실행하지 않는다: 테스트는 각자 데이터를 직접 만든다
 * - 상품이 하나라도 있으면 건너뛴다: 서버를 여러 번 켜도 중복으로 들어가지 않는다
 * - 가격·설명은 개발용 예시 값이다
 * - 이미지는 백엔드 src/main/resources/images/products/ 의 테스트 이미지 (백엔드가 /images/... 로 제공, WebMvcConfig)
 */
@Slf4j
@Component
@Profile("!test")
@RequiredArgsConstructor
public class BaseInitData implements ApplicationRunner {
    private final ProductRepository productRepository;

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        if (productRepository.count() > 0) {
            log.info("[BaseInitData] 상품이 이미 있어 초기 데이터를 넣지 않습니다.");
            return;
        }

        List<Product> products = List.of(
                Product.create("Columbia Nariño", "Colombia",
                        "산미와 단맛이 균형 잡힌 콜롬비아 원두", "/images/products/1.png", 5000, true),
                Product.create("Brazil Serra Do Caparaó", "Brazil",
                        "견과류와 초콜릿 향의 고소한 브라질 원두", "/images/products/2.png", 5000, true),
                Product.create("Columbia Quindío (White Wine Extended Fermentation)", "Colombia",
                        "화이트 와인 효모로 장시간 발효한 콜롬비아 원두", "/images/products/3.png", 5000, true),
                Product.create("Ethiopia Sidamo", "Ethiopia",
                        "꽃향과 과일 산미가 특징인 에티오피아 원두", "/images/products/4.png", 5000, true)
        );
        productRepository.saveAll(products);

        log.info("[BaseInitData] 기본 상품 {}개를 등록했습니다.", products.size());
    }
}
