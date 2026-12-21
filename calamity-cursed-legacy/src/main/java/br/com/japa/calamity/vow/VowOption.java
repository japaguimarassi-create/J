package br.com.japa.calamity.vow;

public record VowOption(
        String id,
        String title,
        int links,
        String description,
        boolean valueObservedInCalamity
) {
}
