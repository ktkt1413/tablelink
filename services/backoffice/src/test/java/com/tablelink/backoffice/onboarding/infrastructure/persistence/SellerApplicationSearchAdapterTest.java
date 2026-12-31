package com.tablelink.backoffice.onboarding.infrastructure.persistence;

import com.tablelink.backoffice.onboarding.application.query.PageQuery;
import com.tablelink.backoffice.onboarding.application.query.SearchSellerApplicationsQuery;
import com.tablelink.backoffice.onboarding.application.result.PageResult;
import com.tablelink.backoffice.onboarding.application.result.SellerApplicationDetail;
import com.tablelink.backoffice.onboarding.infrastructure.persistence.repository.SellerApplicationRepository;
import org.junit.jupiter.api.Test;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class SellerApplicationSearchAdapterTest {

    private final SellerApplicationRepository repository =
            mock(SellerApplicationRepository.class);

    private final SellerApplicationSearchAdapter adapter =
            new SellerApplicationSearchAdapter(repository);

    // 검증 대상 — PageQuery를 Pageable로 변환하고 전체 검색 건수를 유지한다.
    @Test
    void convertsPageQueryAndReturnsPageResult() {
        // Given — 전체 10건이며 두 번째 페이지에는 데이터가 없다.
        SearchSellerApplicationsQuery query =
                new SearchSellerApplicationsQuery(
                        null, 10L, null, "식당", null, null, null
                );

        PageQuery pageQuery = new PageQuery(1, 10);

        PageRequest expectedPageable = PageRequest.of(1, 10);

        when(repository.searchApplication(query, expectedPageable))
                .thenReturn(new PageImpl<>(
                        List.of(),
                        expectedPageable,
                        10L
                ));

        // When — 어댑터를 통해 목록을 조회한다.
        PageResult<SellerApplicationDetail> result =
                adapter.search(query, pageQuery);

        // Then — 페이지 번호와 크기가 올바르게 변환되어 전달된다.
        verify(repository).searchApplication(query, expectedPageable);

        // Then — 현재 목록이 비어 있어도 전체 검색 건수는 유지된다.
        assertTrue(result.content().isEmpty());
        assertEquals(10L, result.totalElements());
    }
}