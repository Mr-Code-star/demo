package com.example.demo.news.application.commandservices;

public sealed interface FavoriteSourceCommandFailure permits FavoriteSourceCommandFailure.Duplicate {
    String messageKey();

    record Duplicate() implements FavoriteSourceCommandFailure {
        @Override
        public String messageKey() { return "favorite.source.error.duplicate";}
    }
}
