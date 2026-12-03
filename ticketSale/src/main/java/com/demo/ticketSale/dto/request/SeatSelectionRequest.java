package com.demo.ticketSale.dto.request;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
@NoArgsConstructor
public class SeatSelectionRequest {

    /** Ids of the physical seats (see {@code SeatResponse.seatId}); between 1 and 6. */
    @NotEmpty
    @Size(max = 6)
    private List<@NotNull Long> seatIds;
}
