package com.tablelink.backoffice.onboarding.application.service;

import com.tablelink.backoffice.onboarding.application.port.out.SearchSellerApplicationsPort;
import com.tablelink.backoffice.onboarding.application.query.SearchSellerApplicationsQuery;
import com.tablelink.backoffice.onboarding.application.result.SellerApplicationDetail;
import org.junit.jupiter.api.Test;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;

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
            new SearchSellerApplicationsQuery(null, 10L, null, "식당", null, null, null);
    private final PageRequest pageable = PageRequest.of(1, 10);

    // 검증 대상 — 검색 조건과 페이지 요청을 Port에 전달하고 결과와 전체 건수를 반환한다.
    @Test
    void returnsSearchResultsWithPagination() {
        // Given — 저장 Port가 두 번째 페이지의 신청서와 전체 검색 건수를 반환한다.
        SellerApplicationDetail detail = new SellerApplicationDetail(
                42L, 10L, 1234567890L, "테스트 식당", "대표자",
                "RESTAURANT", "서울", "02-123-4567", "owner@example.com",
                "PENDING", LocalDateTime.of(2026, 1, 1, 12, 0), null
        );
        when(searchPort.search(query, pageable))
                .thenReturn(new PageImpl<>(List.of(detail), pageable, 11));

        // When — 목록 검색 유스케이스를 실행한다.
        Page<SellerApplicationDetail> actual = service.search(query, pageable);

        // Then — 전달한 검색 조건과 반환된 항목, 페이지 번호 및 전체 건수를 확인한다.
        verify(searchPort).search(query, pageable);
        assertEquals(List.of(detail), actual.getContent());
        assertEquals(1, actual.getNumber());
        assertEquals(11L, actual.getTotalElements());
    }

    // 검증 대상 — 조건에 맞는 신청서가 없으면 빈 페이지를 정상 반환한다.
    @Test
    void returnsEmptyPageWhenNothingMatches() {
        // Given — 저장 Port가 검색 결과가 없는 페이지를 반환한다.
        when(searchPort.search(query, pageable)).thenReturn(Page.empty(pageable));

        // When — 목록 검색 유스케이스를 실행한다.
        Page<SellerApplicationDetail> actual = service.search(query, pageable);

        // Then — 검색이 요청됐고 결과와 전체 건수가 비어 있는지 확인한다.
        verify(searchPort).search(query, pageable);
        assertTrue(actual.isEmpty());
        assertEquals(0L, actual.getTotalElements());
    }
}