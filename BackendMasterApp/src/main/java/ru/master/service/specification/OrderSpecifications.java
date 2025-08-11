package ru.master.service.specification;

import jakarta.persistence.criteria.Join;
import jakarta.persistence.criteria.JoinType;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.jpa.domain.Specification;
import ru.master.service.model.Order;
import ru.master.service.model.ServiceCategory;
import ru.master.service.model.Subservice;
import ru.master.service.model.dto.OrderFilterDto;

public class OrderSpecifications {

    public static Specification<Order> withAdminFilter(OrderFilterDto filter) {
        return (root, query, criteriaBuilder) -> {
            Predicate predicate = criteriaBuilder.conjunction();

            // Фильтрация по статусу заказа
            if (filter.getStatus() != null) {
                predicate = criteriaBuilder.and(predicate,
                        criteriaBuilder.equal(root.get("clientOrderStatus"), filter.getStatus()));
            }

            // Фильтрация по категориям услуг (через подуслугу)
            if (filter.getServiceCategoryIds() != null && !filter.getServiceCategoryIds().isEmpty()) {
                Join<Order, Subservice> subserviceJoin = root.join("subservice", JoinType.LEFT);
                Join<Subservice, ServiceCategory> categoryJoin = subserviceJoin.join("serviceCategory", JoinType.LEFT);

                predicate = criteriaBuilder.and(predicate,
                        categoryJoin.get("id").in(filter.getServiceCategoryIds()));
            }

            // Исключаем записи, у которых clientProfile.id == null
            predicate = criteriaBuilder.and(predicate,
                    criteriaBuilder.isNotNull(root.get("clientProfile").get("id")));

            return predicate;
        };
    }

}
