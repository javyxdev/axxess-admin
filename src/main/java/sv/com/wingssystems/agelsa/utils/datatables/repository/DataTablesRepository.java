package sv.com.wingssystems.agelsa.utils.datatables.repository;

import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.repository.NoRepositoryBean;
import org.springframework.data.repository.PagingAndSortingRepository;
import sv.com.wingssystems.agelsa.utils.datatables.mapping.DataTablesInput;
import sv.com.wingssystems.agelsa.utils.datatables.mapping.DataTablesOutput;
import sv.com.wingssystems.agelsa.utils.select2.S2Request;
import sv.com.wingssystems.agelsa.utils.select2.S2Response;

import java.io.Serializable;
import java.util.function.Function;

/**
 * Convenience interface to allow pulling in {@link PagingAndSortingRepository} and
 * {@link JpaSpecificationExecutor} functionality in one go.
 *
 * @author Damien Arrachequesne
 */
@NoRepositoryBean
public interface DataTablesRepository<T, S extends Serializable>
        extends JpaRepository<T, S>, JpaSpecificationExecutor<T> {

    /**
     * Returns the filtered list for the given {@link DataTablesInput}.
     *
     * @param input the {@link DataTablesInput} mapped from the Ajax request
     * @return a {@link DataTablesOutput}
     */
    DataTablesOutput<T> findAll(DataTablesInput input);

    /**
     * Returns the filtered list for the given {@link DataTablesInput}.
     *
     * @param input                   the {@link DataTablesInput} mapped from the Ajax request
     * @param additionalSpecification an additional {@link Specification} to apply to the query (with
     *                                an "AND" clause)
     * @return a {@link DataTablesOutput}
     */
    DataTablesOutput<T> findAll(DataTablesInput input, Specification<T> additionalSpecification);

    /**
     * Returns the filtered list for the given {@link DataTablesInput}.
     *
     * @param input                     the {@link DataTablesInput} mapped from the Ajax request
     * @param additionalSpecification   an additional {@link Specification} to apply to the query (with
     *                                  an "AND" clause)
     * @param preFilteringSpecification a pre-filtering {@link Specification} to apply to the query
     *                                  (with an "AND" clause)
     * @return a {@link DataTablesOutput}
     */
    DataTablesOutput<T> findAll(DataTablesInput input, Specification<T> additionalSpecification,
                                Specification<T> preFilteringSpecification);

    /**
     * Returns the filtered list for the given {@link DataTablesInput}.
     *
     * @param input     the {@link DataTablesInput} mapped from the Ajax request
     * @param converter the {@link Function} to apply to the results of the query
     * @return a {@link DataTablesOutput}
     */
    <R> DataTablesOutput<R> findAll(DataTablesInput input, Function<T, R> converter);

    /**
     * Returns the filtered list for the given {@link DataTablesInput}.
     *
     * @param input                     the {@link DataTablesInput} mapped from the Ajax request
     * @param additionalSpecification   an additional {@link Specification} to apply to the query (with
     *                                  an "AND" clause)
     * @param preFilteringSpecification a pre-filtering {@link Specification} to apply to the query
     *                                  (with an "AND" clause)
     * @param converter                 the {@link Function} to apply to the results of the query
     * @return a {@link DataTablesOutput}
     */
    <R> DataTablesOutput<R> findAll(DataTablesInput input, Specification<T> additionalSpecification,
                                    Specification<T> preFilteringSpecification, Function<T, R> converter);

    /**
     * @param s2Request                 the {@link S2Request} mapped from the Ajax request
     * @param preFilteringSpecification a pre-filtering {@link Specification} to apply to the query
     *                                  (with an "AND" clause)
     * @return a {@link S2Response}
     */
    S2Response findAll(S2Request s2Request, Specification<T> preFilteringSpecification);

}
