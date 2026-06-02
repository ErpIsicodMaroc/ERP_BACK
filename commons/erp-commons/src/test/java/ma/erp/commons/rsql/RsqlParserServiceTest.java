package ma.erp.commons.rsql;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.data.jpa.domain.Specification;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest(properties = {
    "spring.cloud.config.enabled=false",
    "spring.cloud.discovery.client.enabled=false"
})
class RsqlParserServiceTest {

    // On crée une mini-configuration Spring Boot isolée pour ce test
    @SpringBootApplication
    static class TestConfig {}

    @Autowired
    private DummyRepository dummyRepository;

    @BeforeEach
    void setUp() {
        dummyRepository.save(DummyEntity.builder()
                .name("TestA")
                .age(20)
                .price(new BigDecimal("99.99"))
                .createDate(LocalDate.of(2024, 1, 1))
                .build());

        dummyRepository.save(DummyEntity.builder()
                .name("Isicod")
                .age(35)
                .price(new BigDecimal("500.50"))
                .createDate(LocalDate.of(2024, 5, 10))
                .build());
    }

    @Test
    void shouldFilterByName() {
        // Given
        Specification<DummyEntity> spec = RsqlParserService.parse("name==Isicod");
        // When
        List<DummyEntity> result = dummyRepository.findAll(spec);
        // Then
        assertThat(result).hasSize(1);
        assertThat(result.get(0).getName()).isEqualTo("Isicod");
    }

    @Test
    void shouldFilterByNumberGreaterThan() {
        // Given
        Specification<DummyEntity> spec = RsqlParserService.parse("age>25");
        // Cuando
        List<DummyEntity> result = dummyRepository.findAll(spec);
        // Entonces
        assertThat(result).hasSize(1);
        assertThat(result.get(0).getAge()).isEqualTo(35);
    }
    
    @Test
    void shouldFilterByDateAndPriceIsGreater() {
        // Given (AND Logic)
        Specification<DummyEntity> spec = RsqlParserService.parse("createDate>2024-03-01;price>100");
        // When
        List<DummyEntity> result = dummyRepository.findAll(spec);
        // Then
        assertThat(result).hasSize(1);
        assertThat(result.get(0).getName()).isEqualTo("Isicod");
    }
}
