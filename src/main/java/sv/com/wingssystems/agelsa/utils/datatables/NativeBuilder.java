package sv.com.wingssystems.agelsa.utils.datatables;

import sv.com.wingssystems.agelsa.utils.datatables.mapping.DataTablesInput;

import java.util.HashMap;
import java.util.Map;

public class NativeBuilder extends AbstractPredicateBuilder<Map<String, String>> {

    private final Map<String, String> params;

    public NativeBuilder(DataTablesInput input, Map<String, String> preFilters) {
        super(input);
        params = preFilters == null ? new HashMap<>() : preFilters;
        initPredicatesRecursively(tree);
    }

    @Override
    public Map<String, String> build() {
        return params;
    }

    private void initPredicatesRecursively(Node<Filter> node) {
        if (node.isLeaf()) {
            boolean hasColumnFilter = node.getData() != null;
            if (hasColumnFilter) {
                ColumnFilter columnFilter = (ColumnFilter) node.getData();
                params.put(node.getName(), columnFilter.getSearchValues());
            }
        }
        for (Node<Filter> child : node.getChildren()) {
            if (child.isLeaf()) {
                initPredicatesRecursively(child);
            }
        }
    }
}
