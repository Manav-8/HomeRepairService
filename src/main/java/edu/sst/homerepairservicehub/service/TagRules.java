package edu.sst.homerepairservicehub.service;

import edu.sst.homerepairservicehub.exception.InvalidRequestException;

import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.Locale;
import java.util.Set;

final class TagRules {
    private TagRules() { }

    static Set<String> clean(Set<String> tags) {
        return clean(tags, "tags");
    }

    static Set<String> clean(Set<String> tags, String field) {
        if (tags == null) throw new InvalidRequestException(field, "Tags are required and cannot be null.");
        if (tags.size() > 10) throw new InvalidRequestException(field, "At most 10 tags are allowed.");
        LinkedHashMap<String, String> distinct = new LinkedHashMap<>();
        for (String value : tags) {
            if (value == null || value.isBlank()) throw new InvalidRequestException(field, "Tags cannot be blank.");
            String tag = value.trim();
            if (tag.length() > 40) throw new InvalidRequestException(field, "Each tag must be at most 40 characters.");
            distinct.putIfAbsent(tag.toLowerCase(Locale.ROOT), tag);
        }
        return new LinkedHashSet<>(distinct.values());
    }

    static String searchValue(String tag) {
        if (tag == null || tag.isBlank()) throw new InvalidRequestException("tag", "Search tag must not be blank.");
        String cleaned = tag.trim();
        if (cleaned.length() > 40) throw new InvalidRequestException("tag", "Search tag must be at most 40 characters.");
        return cleaned;
    }
}
