package com.demo.ticketSale.dto.request;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class GenerateSeatsRequest {

    // Le file si chiamano A, B, C... quindi al massimo 26
    @NotNull
    @Min(1)
    @Max(26)
    private Integer rows;

    @NotNull
    @Min(1)
    @Max(100)
    private Integer seatsPerRow;
}
