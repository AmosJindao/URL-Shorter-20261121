package com.urlshortener.model;

public record ImportResult(int index, boolean created, LinkResponse link, String error) {
}
