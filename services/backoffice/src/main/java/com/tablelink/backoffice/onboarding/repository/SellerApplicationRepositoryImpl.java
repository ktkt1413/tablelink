package com.tablelink.backoffice.onboarding.repository;

import com.querydsl.core.BooleanBuilder;
import com.querydsl.jpa.impl.JPAQueryFactory;
import com.tablelink.backoffice.onboarding.application.query.SearchSellerApplicationsQuery;
import com.tablelink.backoffice.onboarding.entity.SellerApplication;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Repository;

import java.util.List;

import static com.tablelink.backoffice.onboarding.entity.QSellerApplication.sellerApplication;

@Repository
@RequiredArgsConstructor
public class SellerApplicationRepositoryImpl implements SellerApplicationRepositoryCustom {

    private final JPAQueryFactory queryFactory;

    @Override
    public Page<SellerApplication> searchApplication(
            SearchSellerApplicationsQuery query, Pageable pageable
    ) {
        BooleanBuilder filters = buildFilters(query);

        List<SellerApplication> applications = queryFactory
                .selectFrom(sellerApplication)
                .where(filters)
                .offset(pageable.getOffset())
                .limit(pageable.getPageSize())
                .fetch();

        Long total = queryFactory
                .select(sellerApplication.count())
                .from(sellerApplication)
                .where(filters)
                .fetchOne();

        return new PageImpl<>(applications, pageable, total == null ? 0L : total);
    }

    private BooleanBuilder buildFilters(SearchSellerApplicationsQuery query) {
        BooleanBuilder filters = new BooleanBuilder();

        if (query.id() != null) {
            filters.and(sellerApplication.id.eq(query.id()));
        }
        if (query.sellerId() != null) {
            filters.and(sellerApplication.sellerId.eq(query.sellerId()));
        }
        if (query.registrationNumber() != null) {
            filters.and(sellerApplication.registrationNumber.eq(query.registrationNumber()));
        }
        if (query.businessName() != null) {
            filters.and(sellerApplication.businessName.containsIgnoreCase(query.businessName()));
        }
        if (query.owner() != null) {
            filters.and(sellerApplication.owner.containsIgnoreCase(query.owner()));
        }
        if (query.createdFrom() != null && query.createdTo() != null) {
            filters.and(sellerApplication.createdAt.between(query.createdFrom(), query.createdTo()));
        } else if (query.createdFrom() != null) {
            filters.and(sellerApplication.createdAt.goe(query.createdFrom()));
        } else if (query.createdTo() != null) {
            filters.and(sellerApplication.createdAt.lt(query.createdTo()));
        }

        return filters;
    }
}