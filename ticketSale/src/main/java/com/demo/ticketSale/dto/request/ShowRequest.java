package com.demo.ticketSale.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class ShowRequest {

    @NotBlank
    @Size(max = 200)
    private String title;

    private String description;

    @Size(max = 60)
    private String genre;

    @Size(max = 500)
    private String imageUrl;

    @NotNull
    @Positive
    private Integer durationMinutes;

    // Opzionale: se assente, in creazione vale true e in modifica resta invariato
    private Boolean active;
}
