package sn.ept.dvdshop.web;

import java.math.BigDecimal;

/** Ligne du catalogue d'une boutique, renvoyée en JSON au front Angular. */
public record CatalogueItemDto(Long filmId,
                               String titre,
                               BigDecimal prixLocation,
                               int dureeLocationJours,
                               BigDecimal prixVente,
                               String devise,
                               Long exemplairesDisponibles) {
}
