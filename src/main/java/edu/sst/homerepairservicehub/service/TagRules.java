package edu.sst.homerepairservicehub.service;

import edu.sst.homerepairservicehub.exception.InvalidRequestException;

import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.Locale;
import java.util.Set;

final class TagRules {
    private TagRules() { }

    static Set<String> clean(Set<String> tags) {
        if (tags == null) throw new InvalidRequestException("Tags are required.");
        LinkedHashMap<String, String> distinct = new LinkedHashMap<>();
        for (String value : tags) {
            if (value == null || value.isBlank()) throw new InvalidRequestException("Tags cannot be blank.");
            String tag = value.trim();
            distinct.putIfAbsent(tag.toLowerCase(Locale.ROOT), tag);
        }
        return new LinkedHashSet<>(distinct.values());
    }

    static String searchValue(String tag) {
        if (tag == null || tag.isBlank()) throw new InvalidRequestException("Search tag must not be blank.");
        return tag.trim();
    }
}
