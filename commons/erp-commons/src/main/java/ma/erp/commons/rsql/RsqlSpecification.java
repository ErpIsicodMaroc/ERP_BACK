package ma.erp.commons.rsql;

import cz.jirutka.rsql.parser.ast.ComparisonNode;
import jakarta.persistence.criteria.*;
import org.springframework.data.jpa.domain.Specification;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Traducteur interne de la requête RSQL vers du code Hibernate/JPA.
 * Gère correctement les Comparable Date, Nombres, String, Decimal...
 */
public class RsqlSpecification<T> implements Specification<T> {

    private final ComparisonNode node;

    public RsqlSpecification(ComparisonNode node) {
        this.node = node;
    }

    @Override
    @SuppressWarnings({"unchecked", "rawtypes"})
    public Predicate toPredicate(Root<T> root, CriteriaQuery<?> query, CriteriaBuilder cb) {
        String field = node.getSelector();
        List<Object> arguments = castArguments(root, field);
        Object value = arguments.get(0);

        switch (node.getOperator().getSymbol()) {
            case "==":
                if (value instanceof String str && str.contains("*")) {
                    return cb.like(cb.lower(root.get(field)), str.replace("*", "%").toLowerCase());
                }
                return cb.equal(root.get(field), value);
            case "!=":
                return cb.notEqual(root.get(field), value);
            case ">":
            case "=gt=":
                return cb.greaterThan(root.get(field), (Comparable) value);
            case "<":
            case "=lt=":
                return cb.lessThan(root.get(field), (Comparable) value);
            case ">=":
            case "=ge=":
                return cb.greaterThanOrEqualTo(root.get(field), (Comparable) value);
            case "<=":
            case "=le=":
                return cb.lessThanOrEqualTo(root.get(field), (Comparable) value);
            case "=in=":
                return root.get(field).in(arguments);
            case "=out=":
                return cb.not(root.get(field).in(arguments));
            default:
                return null;
        }
    }

    @SuppressWarnings({"rawtypes", "unchecked"})
    private List<Object> castArguments(Root<T> root, String field) {
        Class<?> type = root.get(field).getJavaType();
        
        return node.getArguments().stream().map(arg -> {
            if (type.equals(Integer.class) || type.equals(int.class)) return Integer.parseInt(arg);
            if (type.equals(Long.class) || type.equals(long.class)) return Long.parseLong(arg);
            if (type.equals(Double.class) || type.equals(double.class)) return Double.parseDouble(arg);
            if (type.equals(Boolean.class) || type.equals(boolean.class)) return Boolean.parseBoolean(arg);
            if (type.equals(BigDecimal.class)) return new BigDecimal(arg);
            if (type.equals(LocalDate.class)) return LocalDate.parse(arg, DateTimeFormatter.ISO_LOCAL_DATE);
            if (type.equals(LocalDateTime.class)) return LocalDateTime.parse(arg, DateTimeFormatter.ISO_LOCAL_DATE_TIME);
            if (type.isEnum()) return Enum.valueOf((Class<Enum>) type, arg);
            return arg;
        }).collect(Collectors.toList());
    }
}