package com.med.usersapi.application.dto;

/** Bilan d'un import : nombre total d'enregistrements, importés et non importés. */
public record ImportReport(int total, int imported, int notImported) {
}
