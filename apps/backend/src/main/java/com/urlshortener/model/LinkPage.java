package com.urlshortener.model;

import java.util.List;

public record LinkPage(List<LinkResponse> items, String nextCursor) {
}
