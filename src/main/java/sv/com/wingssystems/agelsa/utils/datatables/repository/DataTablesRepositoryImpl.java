package sv.com.wingssystems.agelsa.utils.datatables.repository;

import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Slice;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.support.JpaEntityInformation;
import org.springframework.data.jpa.repository.support.SimpleJpaRepository;
import sv.com.wingssystems.agelsa.utils.Constants;
import sv.com.wingssystems.agelsa.utils.datatables.SpecificationBuilder;
import sv.com.wingssystems.agelsa.utils.datatables.mapping.DataTablesInput;
import sv.com.wingssystems.agelsa.utils.datatables.mapping.DataTablesOutput;
import sv.com.wingssystems.agelsa.utils.select2.S2;
import sv.com.wingssystems.agelsa.utils.select2.S2Description;
import sv.com.wingssystems.agelsa.utils.select2.S2Request;
import sv.com.wingssystems.agelsa.utils.select2.S2Response;
import sv.com.wingssystems.agelsa.utils.specificationbuilder.GenericSpecificationBuilder;

import javax.persistence.EntityManager;
import java.io.Serializable;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.function.Function;
import java.util.stream.Collectors;

@Slf4j
public class DataTablesRepositoryImpl<T extends Serializable, S extends Serializable> extends SimpleJpaRepository<T, S>
        implements DataTablesRepository<T, S> {

    DataTablesRepositoryImpl(JpaEntityInformation<T, ?> entityInformation,
                             EntityManager entityManager) {

        super(entityInformation, entityManager);
    }

    @Override
    public DataTablesOutput<T> findAll(DataTablesInput input) {
        return findAll(input, null, null, null);
    }

    @Override
    public DataTablesOutput<T> findAll(DataTablesInput input,
                                       Specification<T> additionalSpecification) {
        return findAll(input, additionalSpecification, null, null);
    }

    @Override
    public DataTablesOutput<T> findAll(DataTablesInput input,
                                       Specification<T> additionalSpecification, Specification<T> preFilteringSpecification) {
        return findAll(input, additionalSpecification, preFilteringSpecification, null);
    }

    @Override
    public <R> DataTablesOutput<R> findAll(DataTablesInput input, Function<T, R> converter) {
        return findAll(input, null, null, converter);
    }

    @Override
    public <R> DataTablesOutput<R> findAll(DataTablesInput input,
                                           Specification<T> additionalSpecification, Specification<T> preFilteringSpecification,
                                           Function<T, R> converter) {
        DataTablesOutput<R> output = new DataTablesOutput<>();
        output.setDraw(input.getDraw());
        if (input.getLength() == 0) {
            return output;
        }

        try {
            long recordsTotal =
                    preFilteringSpecification == null ? count() : count(preFilteringSpecification);
            if (recordsTotal == 0) {
                return output;
            }
            output.setRecordsTotal(recordsTotal);

            SpecificationBuilder<T> specificationBuilder = new SpecificationBuilder<>(input);
            Page<T> data = findAll(
                    Specification.where(specificationBuilder.build())
                            .and(additionalSpecification)
                            .and(preFilteringSpecification),
                    specificationBuilder.createPageable());

            @SuppressWarnings("unchecked")
            List<R> content =
                    converter == null ? (List<R>) data.getContent() : data.map(converter).getContent();
            output.setData(content);
            output.setRecordsFiltered(data.getTotalElements());

        } catch (Exception e) {
            output.setError(e.toString());
        }

        return output;
    }

    @Override
    public S2Response findAll(S2Request s2Request, Specification<T> preFilteringSpecification) {
        GenericSpecificationBuilder<T> spBuilder = GenericSpecificationBuilder
                .of(super.getDomainClass());
        for (Field field : Arrays.stream(super.getDomainClass().getDeclaredFields()).filter(field -> field.isAnnotationPresent(S2Description.class)).collect(Collectors.toList())) {
            if (s2Request.getQ() != null && !s2Request.getQ().isEmpty()) {
                spBuilder = spBuilder.or().like(field.getName(), s2Request.getQ());
            }
        }
        Specification<T> specification = Specification.where(spBuilder.build()).and(preFilteringSpecification);
        Slice<T> data = super.findAll(specification, PageRequest.of(s2Request.getPage() - 1, s2Request.getRows()));
        List<S2> s2content = new ArrayList<>();
        data.forEach(domainObj ->
                Optional.ofNullable(
                        S2.converter(domainObj, Constants.S2_TEXT_SEPARATOR)
                ).ifPresent(s2content::add)
        );
        return S2Response.of(s2content, S2Response.Pagination.hasMore(data.hasNext()));
    }

}
