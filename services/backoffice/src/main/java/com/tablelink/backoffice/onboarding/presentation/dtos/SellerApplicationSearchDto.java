package com.tablelink.backoffice.onboarding.presentation.dtos;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.tablelink.backoffice.onboarding.application.query.SearchSellerApplicationsQuery;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
public class SellerApplicationSearchDto {

    private Long id;
    private Long sellerId;
    private Long registrationNumber;
    private String businessName;
    private String owner;

    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd'T'HH:mm:ss")
    private LocalDateTime createdFrom;

    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd'T'HH:mm:ss")
    private LocalDateTime createdTo;

    public SearchSellerApplicationsQuery toQuery() {
        return new SearchSellerApplicationsQuery(
                id, sellerId, registrationNumber, businessName, owner,
                createdFrom, createdTo
        );
    }
}