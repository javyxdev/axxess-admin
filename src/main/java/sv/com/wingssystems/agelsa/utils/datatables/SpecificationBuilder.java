package sv.com.wingssystems.agelsa.utils.datatables;

import lombok.SneakyThrows;
import org.hibernate.query.criteria.internal.path.AbstractPathImpl;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.lang.NonNull;
import sv.com.wingssystems.agelsa.utils.datatables.mapping.DataTablesInput;

import javax.persistence.criteria.*;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class SpecificationBuilder<T> extends AbstractPredicateBuilder<Specification<T>> {

    public SpecificationBuilder(DataTablesInput input) {
        super(input);
    }

    @Override
    public Specification<T> build() {
        return new DataTablesSpecification<>();
    }

    private class DataTablesSpecification<S> implements Specification<S> {
        private transient List<Predicate> columnPredicates = new ArrayList<>();
        private transient List<Predicate> globalPredicates = new ArrayList<>();

        @SneakyThrows
        @Override
        public Predicate toPredicate(@NonNull Root<S> root, @NonNull CriteriaQuery<?> query, @NonNull CriteriaBuilder criteriaBuilder) {
            initPredicatesRecursively(tree, root, root, criteriaBuilder);

            boolean isCountQuery = query.getResultType() == Long.class;
            if (isCountQuery) {
                root.getFetches().clear();
            }

            return createFinalPredicate(criteriaBuilder);
        }

        private void initPredicatesRecursively(Node<Filter> node, From<S, S> from, FetchParent<S, S> fetch, CriteriaBuilder criteriaBuilder) throws NoSuchFieldException {
            if (node.isLeaf()) {
                boolean hasColumnFilter = node.getData() != null;
                if (hasColumnFilter) {
                    Filter columnFilter = node.getData();
                    columnPredicates.add(columnFilter.createPredicate(from, criteriaBuilder, node.getName()));
                } else if (hasGlobalFilter) {
                    Filter globalFilter = tree.getData();
                    globalPredicates.add(globalFilter.createPredicate(from, criteriaBuilder, node.getName()));
                }
            }
            for (Node<Filter> child : node.getChildren()) {
                boolean exists = Arrays.stream(from.getJavaType().getDeclaredFields()).anyMatch(field -> field.getName().equals(child.getName()));
                if (exists && (from.get(child.getName()) instanceof AbstractPathImpl) && !(((AbstractPathImpl) from.get(child.getName())).getAttribute().isCollection())) {
                    // ignore methodnames and OneToMany, ManyToMany relationships
                    if (child.isLeaf()) {
                        initPredicatesRecursively(child, from, fetch, criteriaBuilder);
                    } else {
                        Fetch<S, S> childFetch = fetch.fetch(child.getName(), JoinType.LEFT);
                        initPredicatesRecursively(child, (From<S, S>) childFetch, childFetch, criteriaBuilder);
                    }
                }
            }
        }

        private Predicate createFinalPredicate(CriteriaBuilder criteriaBuilder) {
            List<Predicate> allPredicates = new ArrayList<>(columnPredicates);

            if (!globalPredicates.isEmpty()) {
                allPredicates.add(criteriaBuilder.or(globalPredicates.toArray(new Predicate[0])));
            }

            return allPredicates.isEmpty() ? criteriaBuilder.conjunction() : criteriaBuilder.and(allPredicates.toArray(new Predicate[0]));
        }
    }

}
