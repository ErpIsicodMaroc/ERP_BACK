package ma.erp.commons.rsql;

import cz.jirutka.rsql.parser.ast.*;
import org.springframework.data.jpa.domain.Specification;

/**
 * Builder interne RSQL
 */
public class RsqlSpecificationBuilder<T> {

    public Specification<T> build(Node node) {
        if (node instanceof LogicalNode logicalNode) {
            return buildLogical(logicalNode);
        }
        if (node instanceof ComparisonNode comparisonNode) {
            return new RsqlSpecification<>(comparisonNode);
        }
        return null;
    }

    private Specification<T> buildLogical(LogicalNode node) {
        Specification<T> result = build(node.getChildren().get(0));

        for (int i = 1; i < node.getChildren().size(); i++) {
            Specification<T> nextSpec = build(node.getChildren().get(i));
            result = (node.getOperator() == LogicalOperator.AND)
                    ? result.and(nextSpec)
                    : result.or(nextSpec);
        }
        return result;
    }
}