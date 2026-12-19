package com.realmatjip.backoffice.client.dtos;

import jakarta.validation.constraints.NotBlank;

public record ExhibitionCreateArtistRequestDto(
        @NotBlank
        String name
) {
}
