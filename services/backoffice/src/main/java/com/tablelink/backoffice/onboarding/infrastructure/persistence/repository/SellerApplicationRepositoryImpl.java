package com.tablelink.backoffice.onboarding.infrastructure.persistence.repository;

import com.querydsl.core.BooleanBuilder;
import com.querydsl.jpa.impl.JPAQueryFactory;
import com.tablelink.backoffice.onboarding.application.query.SearchSellerApplicationsQuery;
import com.tablelink.backoffice.onboarding.infrastructure.persistence.entity.SellerApplicationJpaEntity;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Repository;

import java.util.List;

import static com.tablelink.backoffice.onboarding.infrastructure.persistence.entity.QSellerApplicationJpaEntity.sellerApplicationJpaEntity;

@Repository
@RequiredArgsConstructor
public class SellerApplicationRepositoryImpl implements SellerApplicationRepositoryCustom {

    private final JPAQueryFactory queryFactory;

    @Override
    public Page<SellerApplicationJpaEntity> searchApplication(
            SearchSellerApplicationsQuery query,
            Pageable pageable
    ) {
        BooleanBuilder filters = buildFilters(query);

        List<SellerApplicationJpaEntity> applications = queryFactory
                .selectFrom(sellerApplicationJpaEntity)
                .where(filters)
                .orderBy(
                        sellerApplicationJpaEntity.createdAt.desc().nullsLast(),
                        sellerApplicationJpaEntity.id.desc()
                )
                .offset(pageable.getOffset())
                .limit(pageable.getPageSize())
                .fetch();

        Long total = queryFactory
                .select(sellerApplicationJpaEntity.count())
                .from(sellerApplicationJpaEntity)
                .where(filters)
                .fetchOne();

        return new PageImpl<>(
                applications,
                pageable,
                total == null ? 0L : total
        );
    }

    private BooleanBuilder buildFilters(SearchSellerApplicationsQuery query) {
        BooleanBuilder filters = new BooleanBuilder();

        if (query.id() != null) {
            filters.and(sellerApplicationJpaEntity.id.eq(query.id()));
        }
        if (query.sellerId() != null) {
            filters.and(sellerApplicationJpaEntity.sellerId.eq(query.sellerId()));
        }
        if (query.registrationNumber() != null) {
            filters.and(sellerApplicationJpaEntity.registrationNumber.eq(query.registrationNumber()));
        }
        if (query.businessName() != null) {
            filters.and(sellerApplicationJpaEntity.businessName.containsIgnoreCase(query.businessName()));
        }
        if (query.owner() != null) {
            filters.and(sellerApplicationJpaEntity.owner.containsIgnoreCase(query.owner()));
        }
        if (query.createdFrom() != null && query.createdTo() != null) {
            filters.and(sellerApplicationJpaEntity.createdAt.between(query.createdFrom(), query.createdTo()));
        } else if (query.createdFrom() != null) {
            filters.and(sellerApplicationJpaEntity.createdAt.goe(query.createdFrom()));
        } else if (query.createdTo() != null) {
            filters.and(sellerApplicationJpaEntity.createdAt.lt(query.createdTo()));
        }

        return filters;
    }
}