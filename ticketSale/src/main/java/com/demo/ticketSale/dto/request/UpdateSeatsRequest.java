package com.demo.ticketSale.dto.request;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
@NoArgsConstructor
public class UpdateSeatsRequest {

    @NotEmpty
    private List<@NotNull Long> seatIds;

    // Se null, il flag non viene modificato; il service richiede che almeno uno sia presente
    private Boolean accessible;

    private Boolean enabled;
}
