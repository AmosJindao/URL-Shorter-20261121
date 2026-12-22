package com.urlshortener.model;

import java.util.List;

public record ImportRequest(List<CreateLinkRequest> links) {
}
