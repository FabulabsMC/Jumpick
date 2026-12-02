package de.overcooked_industries.util;

///Contains flags to or together as inputs to [UnpickUtil#unpickableObjectsExactlyEqual(java.lang.Object, java.lang.Object)], or-ed together
public enum EqualityBitflags {
    //Placeholder so you don't have to write zero ;)
    NONE(0),

    USE_CONTAINS_FOR_STRING_MATCHING(1),
    MATCH_WHOLE_NUMBERS_DIVISIBLE_BY_NUMBER_SEARCHED_FOR(2),
    MATCH_WHOLE_NUMBERS_THAT_ARE_MULTIPLES_OF_NUMBER_SEARCHED_FOR(4),
    SEARCH_FOR_FIELDS(8);


    public final int flag;
    EqualityBitflags(int flag) {
        this.flag = flag;
    }


    public static boolean usesContainsForStringMatching(int flags) {
        return (flags & EqualityBitflags.USE_CONTAINS_FOR_STRING_MATCHING.flag) > 0;
    }

    public static boolean matchWholeNumbersDivisibleByNumberSearchedFor(int flags) {
        return (flags & EqualityBitflags.MATCH_WHOLE_NUMBERS_DIVISIBLE_BY_NUMBER_SEARCHED_FOR.flag) > 0;
    }

    public static boolean matchWholeNumbersThatAreMultiplesOfNumberSearchedFor(int flags) {
        return (flags & EqualityBitflags.MATCH_WHOLE_NUMBERS_THAT_ARE_MULTIPLES_OF_NUMBER_SEARCHED_FOR.flag) > 0;
    }

    public static boolean searchForFields(int flags) {
        return (flags & EqualityBitflags.SEARCH_FOR_FIELDS.flag) > 0;
    }
}