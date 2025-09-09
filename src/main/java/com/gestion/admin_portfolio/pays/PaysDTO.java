package com.gestion.admin_portfolio.pays;

import lombok.Data;

@Data
public class PaysDTO {

    private Long id;

    private String nompaysPays;

    private String codeisoPays;

    private String indicatifPays;

    private String nationalitePays;

    private String flagPays;

    private String coordonneemapsPays;

    public PaysDTO(Long id, String nompaysPays, String nationalitePays) {
        this.id = id;
        this.nompaysPays = nompaysPays;
        this.nationalitePays = nationalitePays;
    }
}
