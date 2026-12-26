package com.tablelink.backoffice.onboarding.repository;

import com.tablelink.backoffice.onboarding.dtos.SellerApplicationResponseDto;
import com.tablelink.backoffice.onboarding.dtos.SellerApplicationSearchDto;
import com.tablelink.backoffice.common.enums.BusinessType;
import com.querydsl.core.BooleanBuilder;
import com.querydsl.core.types.Projections;
import com.querydsl.core.types.dsl.BooleanExpression;
import com.querydsl.jpa.impl.JPAQueryFactory;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

import static com.tablelink.backoffice.onboarding.entity.QSellerApplication.sellerApplication;

@Repository
@RequiredArgsConstructor
public class SellerApplicationRepositoryImpl implements SellerApplicationRepositoryCustom {
    private final JPAQueryFactory queryFactory;

    @Override
    public Page<SellerApplicationResponseDto> searchApplication(SellerApplicationSearchDto searchDto, Pageable pageable) {

        BooleanBuilder builder = new BooleanBuilder();

        //Id 조회
        if (searchDto.getId() != null) {
            builder.and(sellerApplication.id.eq(searchDto.getId()));
        }
        if (searchDto.getSellerId() != null) {
            builder.and(sellerApplication.sellerId.eq(searchDto.getSellerId()));
        }
        if (searchDto.getRegistrationNumber() != null) {
            builder.and(sellerApplication.registrationNumber.eq(searchDto.getRegistrationNumber()));
        }

        // 다중 조건
        builder.and(businessNameContains(searchDto.getBusinessName()));
        builder.and(ownerContains(searchDto.getOwner()));
        builder.and(orderDateBetween(searchDto.getCreatedFrom(), searchDto.getCreatedTo()));
        builder.and(BusinessTypeEq(searchDto.getBusinessType()));

        // 실제 조화
        List<SellerApplicationResponseDto> applications = queryFactory
                .select(Projections.constructor(SellerApplicationResponseDto.class,
                        sellerApplication.id,
                        sellerApplication.sellerId,
                        sellerApplication.registrationNumber,
                        sellerApplication.businessName,
                        sellerApplication.owner,
                        sellerApplication.businessType,
                        sellerApplication.address,
                        sellerApplication.contactNumber,
                        sellerApplication.email,
                        sellerApplication.status,
                        sellerApplication.createdAt,
                        sellerApplication.updatedAt
                ))
                .from(sellerApplication)
                .where(builder)
                .offset(pageable.getOffset())
                .limit(pageable.getPageSize())
                .fetch();
        // 전체 카운트
        Long total = queryFactory
                .select(sellerApplication.count())
                .from(sellerApplication)
                .where(builder)
                .fetchOne();

        long totalCount = (total != null) ? total : 0;

        return new PageImpl<>(applications, pageable, totalCount);
    }

    // 사업명 조회
    private BooleanExpression businessNameContains(String name) {
        return name != null ? sellerApplication.businessName.containsIgnoreCase(name) : null;
    }

    // 사장 이름으로 조회
    private BooleanExpression ownerContains(String name) {
        return name != null ? sellerApplication.owner.containsIgnoreCase(name) : null;
    }

    // 기간 조회
    private BooleanExpression orderDateBetween(LocalDateTime start, LocalDateTime end) {
        if (start != null && end != null) {
            return sellerApplication.createdAt.between(start, end);
        } else if (start != null) {
            return sellerApplication.createdAt.goe(start);
        } else if (end != null) {
            return sellerApplication.createdAt.lt(end);
        } else {
            return null;
        }

    }

    //신청 사업 타입별 조회
    private BooleanExpression BusinessTypeEq(BusinessType type) {
        return type != null ? sellerApplication.businessType.eq(type) : null;
    }
}
