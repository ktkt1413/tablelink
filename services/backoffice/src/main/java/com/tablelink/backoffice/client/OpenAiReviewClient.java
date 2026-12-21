package com.tablelink.backoffice.client;

import com.tablelink.backoffice.application.entity.Application;
import com.tablelink.backoffice.client.dtos.AiReviewResult;

public interface OpenAiReviewClient {
    AiReviewResult review(Application application);
}
