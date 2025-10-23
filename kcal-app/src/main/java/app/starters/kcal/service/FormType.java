package app.starters.kcal.service;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum FormType {

    NEW_PRODUCT("new-product"),
    CHANGE_GOAL("change-goal"),
    NEW_RECORD("new-record"),
    EDIT_RECORD("edit-record");

    private final String key;

    public String getKeyWithSuffix(final String suffix) {
        return key + "-" + suffix;
    }
}
