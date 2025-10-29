package sv.com.wingssystems.agelsa.utils.datatables;

import sv.com.wingssystems.agelsa.utils.datatables.mapping.Search;

import javax.persistence.criteria.CriteriaBuilder;
import javax.persistence.criteria.Expression;
import javax.persistence.criteria.From;
import javax.persistence.criteria.Predicate;

/**
 * Filter which creates a basic "WHERE ... LIKE ..." clause
 */
class GlobalFilter implements Filter {
    protected final Search search;
    private final String escapedRawValue;

    GlobalFilter(Search search) {
        this.search = search;
        escapedRawValue = escapeValue(search.getValue());
    }

    String nullOrTrimmedValue(String value) {
        return "\\NULL".equals(value) ? "NULL" : value.trim();
    }

    private String escapeValue(String filterValue) {
        return "%" + nullOrTrimmedValue(filterValue).toLowerCase()
                .replace("~", "~~")
                .replace("%", "~%")
                .replace("_", "~_") + "%";
    }

    @Override
    public Predicate createPredicate(From<?, ?> from, CriteriaBuilder criteriaBuilder, String attributeName) throws NoSuchFieldException {
        Expression<?> expression = from.get(attributeName);
        return criteriaBuilder.like(criteriaBuilder.lower(expression.as(String.class)), escapedRawValue, '~');
    }
}
