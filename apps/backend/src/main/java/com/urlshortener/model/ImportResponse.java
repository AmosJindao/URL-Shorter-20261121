package com.urlshortener.model;

import java.util.List;

public record ImportResponse(List<ImportResult> results) {
}
