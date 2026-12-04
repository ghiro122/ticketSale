package com.demo.ticketSale.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class TheatreRequest {

    @NotBlank
    @Size(max = 150)
    private String name;

    // Minuscolo, cifre e trattini, senza trattini ai bordi (finisce nell'URL)
    @NotBlank
    @Size(max = 80)
    @Pattern(regexp = "^[a-z0-9]+(-[a-z0-9]+)*$")
    private String slug;

    @Size(max = 100)
    private String city;

    private String description;

    @Size(max = 500)
    private String logoUrl;

    // Formato #RRGGBB, 7 caratteri come la colonna
    @Pattern(regexp = "^#[0-9A-Fa-f]{6}$")
    private String primaryColor;

    // Opzionale: se assente, in creazione vale true e in modifica resta invariato
    private Boolean active;
}
