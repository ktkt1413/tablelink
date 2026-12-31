package com.tablelink.backoffice.onboarding.presentation.controller;

import com.tablelink.backoffice.common.presentation.exception.ApiExceptionHandler;
import com.tablelink.backoffice.onboarding.application.port.in.*;
import com.tablelink.backoffice.onboarding.application.port.out.CreateSellerApplicationPort;
import com.tablelink.backoffice.onboarding.application.port.out.SearchSellerApplicationsPort;
import com.tablelink.backoffice.onboarding.application.query.PageQuery;
import com.tablelink.backoffice.onboarding.application.query.SearchSellerApplicationsQuery;
import com.tablelink.backoffice.onboarding.application.result.PageResult;
import com.tablelink.backoffice.onboarding.application.service.CreateSellerApplicationService;
import com.tablelink.backoffice.onboarding.application.service.SearchSellerApplicationsService;
import com.tablelink.backoffice.user.interceptor.AuthorizationInterceptor;
import com.tablelink.backoffice.user.port.out.LoadApplicationOwnerPort;
import com.tablelink.backoffice.user.resolver.PassportHolderArgumentResolver;
import com.tablelink.backoffice.user.service.ResourceAccessChecker;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.data.web.PageableHandlerMethodArgumentResolver;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.util.List;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class SellerAccessFlowTest {
    private static final String URL = "/backOffice/application";
    private final LoadApplicationOwnerPort owner = mock(LoadApplicationOwnerPort.class);
    private final CreateSellerApplicationPort create = mock(CreateSellerApplicationPort.class);
    private final SearchSellerApplicationsPort search = mock(SearchSellerApplicationsPort.class);
    private MockMvc mvc;

    @BeforeEach
    void setUp() {
        var controller = new OnboardingController(
                mock(GetSellerApplicationUseCase.class), new CreateSellerApplicationService(create),
                mock(DeleteSellerApplicationUseCase.class), mock(UpdateSellerApplicationUseCase.class),
                new SearchSellerApplicationsService(search), mock(RequestSellerApplicationApprovalUseCase.class),
                mock(RejectSellerApplicationUseCase.class), mock(ApproveSellerApplicationUseCase.class)
        );
        mvc = MockMvcBuilders.standaloneSetup(controller)
                .addInterceptors(new AuthorizationInterceptor(new ResourceAccessChecker(owner)))
                .setControllerAdvice(new ApiExceptionHandler())
                .setCustomArgumentResolvers(new PassportHolderArgumentResolver(),
                        new PageableHandlerMethodArgumentResolver())
                .build();
    }

    // 검증 대상 — 역할에 맞는 판매자 조건과 기존 검색어, 페이지를 함께 전달한다.
    @ParameterizedTest
    @CsvSource({"SELLER, null, 10", "SELLER, 10, 10", "MASTER, null, ", "MASTER, 20, 20"})
    void scopesSearch(String role, String requested, Long expected) throws Exception {
        // Given — 10번 사용자가 식당을 검색한다.
        when(search.search(any(), any())).thenReturn(new PageResult<>(List.of(), 0L));
        String body = """
                {"businessName":"식당","sellerId":%s}
                """.formatted(requested);

        // When — 목록을 요청한다.
        var response = mvc.perform(get(URL).param("page", "1").param("size", "10")
                .header("X-User-Id", "10").header("X-User-Role", role)
                .contentType("application/json").content(body));

        // Then — 단건 소유자 조회 없이 올바른 조건을 적용한다.
        response.andExpect(status().isOk());
        verify(search).search(new SearchSellerApplicationsQuery(
                null, expected, null, "식당", null, null, null), new PageQuery(1, 10));
        verifyNoInteractions(owner);
    }

    // 검증 대상 — 다른 판매자 명의의 생성과 조회를 거절하고 일반 사용자도 차단한다.
    @ParameterizedTest
    @ValueSource(strings = {"SELLER", "NORMAL"})
    void deniesUnauthorizedAccess(String role) throws Exception {
        // Given — 10번 사용자가 20번 판매자를 지정한다.
        String body = """
                {"sellerId":20,"registrationNumber":1234567890,"businessName":"식당","owner":"대표",
                 "address":"서울","contactNumber":"02-123-4567","email":"owner@example.com"}
                """;

        // When — 생성과 목록 조회를 각각 요청한다.
        var creation = mvc.perform(post(URL).header("X-User-Id", "10").header("X-User-Role", role)
                .contentType("application/json").content(body));
        var listing = mvc.perform(get(URL).header("X-User-Id", "10").header("X-User-Role", role)
                .contentType("application/json").content("{\"sellerId\":20}"));

        // Then — 두 요청 모두 403으로 종료되고 저장소에 접근하지 않는다.
        creation.andExpect(status().isForbidden());
        listing.andExpect(status().isForbidden());
        verifyNoInteractions(owner, create, search);
    }
}
