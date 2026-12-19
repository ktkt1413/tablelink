package com.realmatjip.backoffice.client.service;

import com.realmatjip.backoffice.application.entity.Application;
import com.realmatjip.backoffice.client.dtos.AiReviewResult;

public interface OpenAiReviewClient {
    AiReviewResult review(Application application);
}
