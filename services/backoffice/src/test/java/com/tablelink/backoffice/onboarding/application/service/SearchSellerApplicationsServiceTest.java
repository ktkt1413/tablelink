package com.tablelink.backoffice.onboarding.application.service;

import com.tablelink.backoffice.onboarding.application.access.SellerAccess;

import com.tablelink.backoffice.onboarding.application.port.out.SearchSellerApplicationsPort;
import com.tablelink.backoffice.onboarding.application.query.PageQuery;
import com.tablelink.backoffice.onboarding.application.query.SearchSellerApplicationsQuery;
import com.tablelink.backoffice.onboarding.application.result.PageResult;
import com.tablelink.backoffice.onboarding.application.result.SellerApplicationDetail;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class SearchSellerApplicationsServiceTest {

    private final SearchSellerApplicationsPort searchPort =
            mock(SearchSellerApplicationsPort.class);

    private final SearchSellerApplicationsService service =
            new SearchSellerApplicationsService(searchPort);

    private final SearchSellerApplicationsQuery query =
            new SearchSellerApplicationsQuery(
                    null, 10L, null, "식당", null, null, null
            );

    private final PageQuery pageQuery = new PageQuery(1, 10);

    // 검증 대상 — 검색 조건과 페이지 정보를 Port에 전달하고 조회 결과를 반환한다.
    @Test
    void returnsSearchResultsWithPagination() {
        // Given — 두 번째 페이지에 신청서 1건이 있고 전체 검색 결과는 11건이다.
        SellerApplicationDetail detail = new SellerApplicationDetail(
                42L, 10L, 1234567890L, "테스트 식당", "대표자",
                "서울", "02-123-4567", "owner@example.com",
                "PENDING", LocalDateTime.of(2026, 1, 1, 12, 0), null
        );

        PageResult<SellerApplicationDetail> expected =
                new PageResult<>(List.of(detail), 11L);

        when(searchPort.search(query, pageQuery))
                .thenReturn(expected);

        // When — 목록 검색 유스케이스를 실행한다.
        PageResult<SellerApplicationDetail> actual =
                service.search(new SellerAccess(10L, SellerAccess.Role.SELLER), query, pageQuery);

        // Then — 검색 조건과 페이지 정보가 전달되고 조회 결과가 일치한다.
        verify(searchPort).search(query, pageQuery);
        assertEquals(List.of(detail), actual.content());
        assertEquals(11L, actual.totalElements());
    }

    // 검증 대상 — 검색 결과가 없으면 빈 목록과 전체 건수 0을 반환한다.
    @Test
    void returnsEmptyPageWhenNothingMatches() {
        // Given — 검색 조건에 해당하는 신청서가 없다.
        when(searchPort.search(query, pageQuery))
                .thenReturn(new PageResult<>(List.of(), 0L));

        // When — 목록 검색 유스케이스를 실행한다.
        PageResult<SellerApplicationDetail> actual =
                service.search(new SellerAccess(10L, SellerAccess.Role.SELLER), query, pageQuery);

        // Then — 빈 목록과 전체 검색 건수 0을 반환한다.
        verify(searchPort).search(query, pageQuery);
        assertTrue(actual.content().isEmpty());
        assertEquals(0L, actual.totalElements());
    }
}
